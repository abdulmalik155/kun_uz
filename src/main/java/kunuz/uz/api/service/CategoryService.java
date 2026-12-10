package kunuz.uz.api.service;

import kunuz.uz.api.dto.request.CategoryRequestDTO;
import kunuz.uz.api.dto.response.CategoryResponseDTO;
import kunuz.uz.api.entity.CategoryEntity;
import kunuz.uz.api.enums.Language;
import kunuz.uz.api.exceptions.AccessForbiddenException;
import kunuz.uz.api.exceptions.UnauthorizedProfileException;
import kunuz.uz.api.exceptions.category.CategoryExistsException;
import kunuz.uz.api.exceptions.category.CategoryNotFoundException;
import kunuz.uz.api.mapper.category.CategoryShort;
import kunuz.uz.api.repository.interfaces.CategoryRepository;
import kunuz.uz.api.util.CategoryUtil;
import kunuz.uz.api.util.LanguageUtil;
import kunuz.uz.api.util.SecurityUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
@Slf4j
public class CategoryService {

    @Autowired
    private CategoryRepository repository;

    @Autowired
    private CategoryUtil util;

    @Autowired
    private MessageSource messageSource;

    @Transactional
    public CategoryResponseDTO create(CategoryRequestDTO newDto) {
        Long creatorId = SecurityUtil.currentUserId();
        checkKeyAndOrder(newDto);
        CategoryEntity entity = util.toEntity(newDto, new CategoryEntity());
        entity.setVisible(true);
        entity.setCreatorId(creatorId);
        CategoryResponseDTO responseDTO = util.toDto(repository.save(entity));
        log.info("Category with id:{}, key:{} is created by profile with id:{}", entity.getId(), entity.getKey(), creatorId);
        return responseDTO;
    }

    @Transactional
    public CategoryResponseDTO update(Integer id, CategoryRequestDTO newDto) {
        checkKeyAndOrder(id, newDto);
        CategoryEntity existingEntity = getEntityOrThrow(id);
        Long creatorId = SecurityUtil.currentUserId();
        if (!existingEntity.getCreatorId().equals(creatorId)) {
            log.warn("Unauthorized profile with id:{} trying to update category with id:{}", creatorId, existingEntity.getId());
            throw new AccessForbiddenException(
                    messageSource
                            .getMessage("category.forbidden.profile",null, Locale.of(LanguageUtil.currentLang().name().toLowerCase()))
            );
        }
        existingEntity.setUpdatedDate(LocalDateTime.now());
        CategoryEntity updatedEntity = repository.save(util.toEntity(newDto, existingEntity));
        CategoryResponseDTO responseDTO = util.toDto(updatedEntity);
        log.info("Category with id:{} is updated from key:{} to key:{}  by profileId:{}",
                existingEntity.getId(), existingEntity.getKey(), updatedEntity.getKey(), creatorId);
        return responseDTO;
    }

    @Transactional
    public void delete(Integer id) {
        Long creatorId = SecurityUtil.currentUserId();
        CategoryEntity existing = getEntityOrThrow(id);
        if (!existing.getCreatorId().equals(creatorId)) {
            log.warn("Profile with id:{} is not the owner of category with id:{}", creatorId, id);
            throw new AccessForbiddenException(
                    messageSource
                            .getMessage("category.forbidden.changes",null, Locale.of(LanguageUtil.currentLang().name().toLowerCase())));
        }
        repository.updateVisibleById(id,LocalDateTime.now());
        log.info("Category with id:{} is soft deleted (visible=false) by profile with id:{}", id, creatorId);
    }

    public List<CategoryResponseDTO> all() {
        return util.toDtoList(repository.allSortedByOrder());
    }

    public List<CategoryShort> allByLanguage(Language language) {
        if (language == null) {
            throw new IllegalArgumentException("Language of category name can not be empty");
        }
        List<CategoryShort> entities = repository.allByLanguage(language.toString());
        return entities;
    }

    private CategoryEntity getEntityOrThrow(Integer id) {
        Optional<CategoryEntity> optional = repository.findById(id);
        if (optional.isEmpty()) {
            log.warn("Category with id:{} not found", id);
            throw new CategoryNotFoundException(
                    messageSource
                            .getMessage("category.not.found",null, Locale.of(LanguageUtil.currentLang().name().toLowerCase()))
            );
        }
        return optional.get();
    }

    private void checkKeyAndOrder(CategoryRequestDTO newDto) {
        Long adminId = SecurityUtil.currentUserId();
        Optional<CategoryEntity> optionalByKey = repository.findByKey(newDto.getKey());
        if (optionalByKey.isPresent()) {
            log.warn("Admin with id:{} is trying to create existing category with key:{}", adminId, newDto.getKey());
            throw new CategoryExistsException(
                    messageSource
                            .getMessage("category.already.exists",null, Locale.of(LanguageUtil.currentLang().name().toLowerCase()))
            );
        }
        Optional<CategoryEntity> optionalByOrder = repository.findByOrderNumber(newDto.getOrderNumber());
        if (optionalByOrder.isPresent()) {
            log.warn("Admin with id:{} is trying to create existing category with order number:{}",adminId, newDto.getOrderNumber());
            throw new IllegalArgumentException(
                    messageSource
                            .getMessage("category.position.taken",null, Locale.of(LanguageUtil.currentLang().name().toLowerCase())));
        }
    }

    private void checkKeyAndOrder(Integer id, CategoryRequestDTO newDto) {
        Long adminId = SecurityUtil.currentUserId();
        Optional<CategoryEntity> optionalByKey = repository.findByKey(newDto.getKey());
        if (optionalByKey.isPresent() && !optionalByKey.get().getId().equals(id)) {
            log.warn("Admin with id:{} is trying to update category with id:{} with existing key:{}",adminId,id,newDto.getKey());
            throw new CategoryExistsException(
                    messageSource
                            .getMessage("category.already.exists",null, Locale.of(LanguageUtil.currentLang().name().toLowerCase()))
            );
        }
        Optional<CategoryEntity> optionalByOrder = repository.findByOrderNumber(newDto.getOrderNumber());
        if (optionalByOrder.isPresent() && !optionalByOrder.get().getId().equals(id)) {
            log.warn("Admin with id:{} is trying to update category with id:{} with taken order number:{}",adminId,id,newDto.getOrderNumber());
            throw new IllegalArgumentException(
                    messageSource
                            .getMessage("category.position.taken",null, Locale.of(LanguageUtil.currentLang().name().toLowerCase()))
            );
        }
    }

}
