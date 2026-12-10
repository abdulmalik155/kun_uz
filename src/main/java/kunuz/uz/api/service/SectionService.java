package kunuz.uz.api.service;

import kunuz.uz.api.dto.request.SectionRequestDTO;
import kunuz.uz.api.dto.response.SectionResponseDTO;
import kunuz.uz.api.entity.SectionEntity;
import kunuz.uz.api.enums.Language;
import kunuz.uz.api.exceptions.AccessForbiddenException;
import kunuz.uz.api.exceptions.section.SectionExistsException;
import kunuz.uz.api.exceptions.section.SectionNotFoundException;
import kunuz.uz.api.mapper.section.SectionShort;
import kunuz.uz.api.repository.interfaces.SectionRepository;
import kunuz.uz.api.util.LanguageUtil;
import kunuz.uz.api.util.SectionUtil;
import kunuz.uz.api.util.SecurityUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
@Slf4j
public class SectionService {

    @Autowired
    private SectionRepository repository;

    @Autowired
    private SectionUtil util;

    @Autowired
    private MessageSource messageSource;

    public SectionResponseDTO create(SectionRequestDTO newDto) {
        Long adminId = SecurityUtil.currentUserId();
        checkKeyAndOrder(newDto);
        SectionEntity entityToSave = util.toEntity(newDto, new SectionEntity());
        entityToSave.setVisible(true);
        entityToSave.setAdminId(adminId);
        SectionEntity savedEntity = repository.save(entityToSave);
        SectionResponseDTO responseDTO = util.toDto(savedEntity);
        log.info("Section with id:{} was created by admin with id:{}", savedEntity.getId(), adminId);
        return responseDTO;
    }

    public SectionResponseDTO update(Integer id, SectionRequestDTO newDto) {
        checkKeyAndOrder(id, newDto);
        SectionEntity existing = getEntityOrThrow(id);
        Long adminId = SecurityUtil.currentUserId();
        if (!existing.getAdminId().equals(adminId)) {
            log.warn("Admin with id:{} is not the creator of section with id:{}", adminId, existing.getId());
            throw new AccessForbiddenException(
                    messageSource
                            .getMessage("section.forbidden.profile", null, Locale.of(LanguageUtil.currentLang().name().toLowerCase()))
            );
        }
        existing.setUpdatedDate(LocalDateTime.now());
        SectionEntity updatedEntity = repository.save(util.toEntity(newDto, existing));
        SectionResponseDTO responseDTO = util.toDto(updatedEntity);
        log.info("Section with id:{} is updated from key:{} to key:{}  by profileId:{}",
                existing.getId(), existing.getKey(), updatedEntity.getKey(), adminId);
        return responseDTO;
    }

    public void deleteById(Integer id) {
        Long adminId = SecurityUtil.currentUserId();
        SectionEntity existing = getEntityOrThrow(id);
        if (!existing.getAdminId().equals(adminId)) {
            log.warn("Admin with id:{} is not the creator of section with id:{}", adminId, id);
            throw new AccessForbiddenException(
                    messageSource
                            .getMessage("section.forbidden.profile", null, Locale.of(LanguageUtil.currentLang().name().toLowerCase()))
            );
        }
        repository.updateVisibleById(id, LocalDateTime.now());
        log.info("Section with id:{} is soft deleted (visible=false) by profile with id:{}", id, adminId);
    }

    public List<SectionResponseDTO> all() {
        List<SectionEntity> entities = repository.allSortedByOrderNumber();
        return util.toDtoList(entities);
    }

    public List<SectionShort> getByLanguage(Language language) {
        if (language == null) {
            throw new IllegalArgumentException("Language of name of section can not be empty");
        }
        List<SectionShort> entities = repository.getByLanguage(language.toString());
        return entities;
    }

    private void checkKeyAndOrder(SectionRequestDTO newDto) {
        Long adminId = SecurityUtil.currentUserId();
        Optional<SectionEntity> optionalKey = repository.findByKey(newDto.getKey());
        if (optionalKey.isPresent()) {
            log.warn("Admin with id:{} is trying to create existing section with key:{}", adminId, newDto.getKey());
            throw new SectionExistsException(
                    messageSource
                            .getMessage("section.already.exists", null, Locale.of(LanguageUtil.currentLang().name().toLowerCase()))
            );
        }
        Optional<SectionEntity> optionalOrder = repository.findByOrderNumber(newDto.getOrderNumber());
        if (optionalOrder.isPresent()) {
            log.warn("Admin with id:{} is trying to create existing section with order number:{}",adminId, newDto.getOrderNumber());
            throw new IllegalArgumentException(
                    messageSource
                            .getMessage("section.position.taken", null, Locale.of(LanguageUtil.currentLang().name().toLowerCase()))
            );
        }
    }

    private void checkKeyAndOrder(Integer id, SectionRequestDTO newDto) {
        Long adminId = SecurityUtil.currentUserId();
        Optional<SectionEntity> optionalKey = repository.findByKey(newDto.getKey());
        if (optionalKey.isPresent() && !optionalKey.get().getId().equals(id)) {
            log.warn("Admin with id:{} is trying to update section with id:{} with existing key:{}",adminId,id,newDto.getKey());
            throw new SectionExistsException(
                    messageSource
                            .getMessage("section.already.exists", null, Locale.of(LanguageUtil.currentLang().name().toLowerCase()))
            );
        }
        Optional<SectionEntity> optionalOrder = repository.findByOrderNumber(newDto.getOrderNumber());
        if (optionalOrder.isPresent() && !optionalOrder.get().getId().equals(id)) {
            log.warn("Admin with id:{} is trying to update section with id:{} with taken order number:{}",adminId,id,newDto.getOrderNumber());
            throw new IllegalArgumentException(
                    messageSource
                            .getMessage("section.position.taken", null, Locale.of(LanguageUtil.currentLang().name().toLowerCase()))
            );
        }
    }

    private SectionEntity getEntityOrThrow(Integer id) {
        Optional<SectionEntity> optional = repository.findById(id);
        if (optional.isEmpty()) {
            log.warn("Couldn't find section with id:{}", id);
            throw new SectionNotFoundException(
                    messageSource
                            .getMessage("section.not.found", null, Locale.of(LanguageUtil.currentLang().name().toLowerCase()))
            );
        }
        return optional.get();
    }
}
