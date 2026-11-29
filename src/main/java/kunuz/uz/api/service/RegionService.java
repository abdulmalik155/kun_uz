package kunuz.uz.api.service;

import kunuz.uz.api.dto.request.RegionRequestDTO;
import kunuz.uz.api.dto.response.RegionResponseDTO;
import kunuz.uz.api.dto.response.RegionShortDTO;
import kunuz.uz.api.entity.RegionEntity;
import kunuz.uz.api.enums.Language;
import kunuz.uz.api.exceptions.AppBadException;
import kunuz.uz.api.exceptions.UnauthorizedProfileException;
import kunuz.uz.api.exceptions.region.RegionExistsException;
import kunuz.uz.api.exceptions.region.RegionNotFoundException;
import kunuz.uz.api.mapper.region.RegionShort;
import kunuz.uz.api.repository.interfaces.RegionRepository;
import kunuz.uz.api.util.RegionUtil;
import kunuz.uz.api.util.SecurityUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class RegionService {

    @Autowired
    private RegionRepository repository;

    @Autowired
    private RegionUtil util;

    public RegionResponseDTO create(RegionRequestDTO newDto) {
        checkKeyAndOrder(newDto);
        RegionEntity entity = util.toEntity(newDto, new RegionEntity());
        entity.setVisible(true);
        entity.setAdminId(SecurityUtil.currentUserId());
        RegionEntity saved = repository.save(entity);
        RegionResponseDTO responseDTO = util.toDto(saved);
        return responseDTO;
    }

    public RegionResponseDTO update(Integer regionId, RegionRequestDTO dto) {
        checkKeyAndOrder(regionId, dto);
        RegionEntity existing = getEntityOrThrow(regionId);
        if (!existing.getAdminId().equals(SecurityUtil.currentUserId()))
            throw new UnauthorizedProfileException("Unauthorized to make changes to this region");
        RegionEntity updated = repository.save(util.toEntity(dto, existing));
        RegionResponseDTO responseDTO = util.toDto(updated);
        return responseDTO;
    }

    public void delete(Integer id) {
        RegionEntity existing = getEntityOrThrow(id);
        if (!existing.getAdminId().equals(SecurityUtil.currentUserId()))
            throw new UnauthorizedProfileException("Unauthorized to delete this region");
        repository.updateVisibleById(id);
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

    private RegionEntity getEntityOrThrow(Integer id) {
        return repository.findById(id)
                .orElseThrow(
                        () -> new RegionNotFoundException(String.format("Region with given %s id doesn't exist", id)));
    }

    private void checkKeyAndOrder(RegionRequestDTO newDto) {
        Optional<RegionEntity> optionalKey = repository.findByKey(newDto.getKey());
        if (optionalKey.isPresent()) {
            throw new RegionExistsException("Region exists");
        }
        Optional<RegionEntity> optionalOrder = repository.findByOrderNumber(newDto.getOrderNumber());
        if (optionalOrder.isPresent()) {
            throw new IllegalArgumentException("This position is taken");
        }
    }

    private void checkKeyAndOrder(Integer id, RegionRequestDTO newDto) {
        Optional<RegionEntity> optionalKey = repository.findByKey(newDto.getKey());
        if (optionalKey.isPresent() && !optionalKey.get().getId().equals(id)) {
            throw new RegionExistsException("Region exists");
        }
        Optional<RegionEntity> optionalOrder = repository.findByOrderNumber(newDto.getOrderNumber());
        if (optionalOrder.isPresent() && !optionalOrder.get().getId().equals(id)) {
            throw new IllegalArgumentException("This position is taken");
        }
    }

    public RegionShortDTO getByArticleId(UUID articleId, Language language){
        Optional<RegionShort> regionShort = repository.findByArticleId(articleId, language.name());
        if(regionShort.isEmpty()){
            throw new AppBadException("Region was not found for this article");
        }
        RegionShort region = regionShort.get();
        RegionShortDTO dto = new RegionShortDTO();
        dto.setId(region.getId());
        dto.setName(region.getName());
        dto.setKey(region.getKey());
        return dto;
    }


    public Map<UUID, RegionShortDTO> getAllByArticleIdList(List<UUID> articleIds, Language language) {
        List<RegionShort> resultList = repository.findAllByArticleIdList(articleIds, language.name());
        Map<UUID, RegionShortDTO> regionShortDTOMap = new LinkedHashMap<>();
        for (RegionShort regionShort : resultList) {
            UUID articleId = regionShort.getArticleId();
            RegionShortDTO dto = new RegionShortDTO();
            dto.setId(regionShort.getId());
            dto.setKey(regionShort.getKey());
            dto.setName(regionShort.getName());
            regionShortDTOMap.put(articleId, dto);
        }
        return regionShortDTOMap;
    }
}
