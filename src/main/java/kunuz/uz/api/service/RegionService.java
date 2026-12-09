package kunuz.uz.api.service;

import kunuz.uz.api.dto.request.RegionRequestDTO;
import kunuz.uz.api.dto.response.RegionResponseDTO;
import kunuz.uz.api.entity.RegionEntity;
import kunuz.uz.api.enums.Language;
import kunuz.uz.api.exceptions.AccessForbiddenException;
import kunuz.uz.api.exceptions.AppBadException;
import kunuz.uz.api.exceptions.region.RegionExistsException;
import kunuz.uz.api.exceptions.region.RegionNotFoundException;
import kunuz.uz.api.mapper.region.RegionShort;
import kunuz.uz.api.repository.interfaces.RegionRepository;
import kunuz.uz.api.util.RegionUtil;
import kunuz.uz.api.util.SecurityUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class RegionService {

    @Autowired
    private RegionRepository repository;

    @Autowired
    private RegionUtil util;

    public RegionResponseDTO create(RegionRequestDTO newDto) {
        Long adminId = SecurityUtil.currentUserId();
        checkKeyAndOrder(newDto);
        RegionEntity entity = util.toEntity(newDto, new RegionEntity());
        entity.setVisible(true);
        entity.setAdminId(adminId);
        RegionEntity saved = repository.save(entity);
        log.info("Region with id:{} was saved by admin with id:{}", entity.getId(), adminId);
        RegionResponseDTO responseDTO = util.toDto(saved);
        return responseDTO;
    }

    public RegionResponseDTO update(Integer regionId, RegionRequestDTO dto) {
        Long adminId = SecurityUtil.currentUserId();
        checkKeyAndOrder(regionId, dto);
        RegionEntity existing = getOrThrow(regionId);
        if (!existing.getAdminId().equals(adminId)) {
            log.warn("Admin with id:{} is not the creator of region with id:{}", adminId, existing.getId());
            throw new AccessForbiddenException("Unauthorized to make changes to this region");
        }
        existing.setUpdatedDate(LocalDateTime.now());
        RegionEntity updated = repository.save(util.toEntity(dto, existing));
        log.info("Region with id:{} was updated by admin with id:{}", existing.getId(), adminId);
        RegionResponseDTO responseDTO = util.toDto(updated);
        return responseDTO;
    }

    public void delete(Integer id) {
        Long adminId = SecurityUtil.currentUserId();
        RegionEntity existing = getOrThrow(id);
        if (!existing.getAdminId().equals(adminId)) {
            log.warn("Admin with id:{} is not the creator of region with id:{}", adminId, existing.getId());
            throw new AccessForbiddenException("Unauthorized to delete this region");
        }
        repository.updateVisibleById(id, LocalDateTime.now());
        log.info("Region with id:{} was soft deleted (visible=false) by admin with id:{}", existing.getId(), adminId);
    }

    public List<RegionResponseDTO> all(/**/) {
        List<RegionEntity> entities = repository.allSortedByCreatedDate();
        return util.toDtoList(entities);
    }

    public List<RegionShort> getByLanguage(Language language) {
        if (language == null) {
            throw new IllegalArgumentException("Language of name of region is required");
        }
        List<RegionShort> entities = repository.getByLanguage(language.toString());
        return entities;
    }

    private RegionEntity getOrThrow(Integer id) {
        Optional<RegionEntity> optional = repository.findById(id);
        if (optional.isEmpty()) {
            log.warn("Couldn't find region with id:{}", id);
            throw new RegionNotFoundException("Region not found");
        }
        return optional.get();
    }

    private void checkKeyAndOrder(RegionRequestDTO newDto) {
        Long adminId = SecurityUtil.currentUserId();
        Optional<RegionEntity> optionalByKey = repository.findByKey(newDto.getKey());
        if (optionalByKey.isPresent()) {
            log.warn("Admin with id:{} is trying to create existing region with key:{}",adminId, newDto.getKey());
            throw new RegionExistsException("Region already exists");
        }
        Optional<RegionEntity> optionalOrder = repository.findByOrderNumber(newDto.getOrderNumber());
        if (optionalOrder.isPresent()) {
            log.warn("Admin with id:{} is trying to create existing region with order number:{}",adminId, newDto.getOrderNumber());
            throw new IllegalArgumentException("This position is taken");
        }
    }

    private void checkKeyAndOrder(Integer id, RegionRequestDTO newDto) {
        Long adminId = SecurityUtil.currentUserId();
        Optional<RegionEntity> optionalKey = repository.findByKey(newDto.getKey());
        if (optionalKey.isPresent() && !optionalKey.get().getId().equals(id)) {
            log.warn("Admin with id:{} is trying to update region with id:{} with existing key:{}",adminId,id,newDto.getKey());
            throw new AppBadException("Region with given key already exists");
        }
        Optional<RegionEntity> optionalOrder = repository.findByOrderNumber(newDto.getOrderNumber());
        if (optionalOrder.isPresent() && !optionalOrder.get().getId().equals(id)) {
            log.warn("Admin with id:{} is trying to update region with id:{} with taken order number:{}",adminId,id,newDto.getOrderNumber());
            throw new IllegalArgumentException("This position is taken");
        }
    }

}
