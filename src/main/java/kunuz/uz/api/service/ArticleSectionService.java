package kunuz.uz.api.service;

import kunuz.uz.api.dto.response.CategoryShortDTO;
import kunuz.uz.api.dto.response.SectionResponseDTO;
import kunuz.uz.api.dto.response.SectionShortDTO;
import kunuz.uz.api.entity.ArticleSectionEntity;
import kunuz.uz.api.entity.SectionEntity;
import kunuz.uz.api.enums.Language;
import kunuz.uz.api.mapper.category.CategoryShort;
import kunuz.uz.api.mapper.section.SectionShort;
import kunuz.uz.api.repository.interfaces.ArticleSectionRepository;
import kunuz.uz.api.util.SectionUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ArticleSectionService {

    @Autowired
    private ArticleSectionRepository repository;

    @Autowired
    private SectionUtil util;

    public void create(UUID articleId, List<Integer> sectionList) {
        for (Integer sectionId : sectionList) {
            ArticleSectionEntity entity = new ArticleSectionEntity();
            entity.setArticleId(articleId);
            entity.setSectionId(sectionId);
            repository.save(entity);
        }
    }

    public void merge(UUID articleId, List<Integer> newList) {
        List<SectionEntity> old = getAllByArticleId(articleId);
        List<Integer> oldList = new LinkedList<>();
        for (SectionEntity entity : old) {
            oldList.add(entity.getId());
        }
        for (Integer sectionId : newList) {
            if (!oldList.contains(sectionId)) {
                create(articleId, sectionId);
            }
        }
        for (Integer sectionId : oldList) {
            if (!newList.contains(sectionId)) {
                deleteByArticleAndCategoryIds(articleId, sectionId);
            }
        }
    }

    private void deleteByArticleAndCategoryIds(UUID articleId, Integer sectionId) {
        repository.deleteByArticleAndSectionIds(articleId, sectionId);
    }

    private void deleteByArticleId(UUID articleId) {
        repository.deleteByArticleId(articleId);
    }

    public List<SectionEntity> getAllByArticleId(UUID articleId) {
        return repository.findAllByArticleId(articleId);
    }

    public List<SectionResponseDTO> getAllDTOByArticleId(UUID articleId) {
        List<SectionResponseDTO> responseList = new LinkedList<>();

        for (SectionEntity sectionEntity : repository.findAllByArticleId(articleId)) {
            responseList.add(util.toDto(sectionEntity));
        }
        return responseList;
    }

    public void create(UUID articleId, Integer sectionId) {
        ArticleSectionEntity entity = new ArticleSectionEntity();
        entity.setArticleId(articleId);
        entity.setSectionId(sectionId);
        repository.save(entity);
    }

    public List<SectionShort> getAllByArticleIdShort(UUID articleId) {
        return repository.getAllByArticleIdShort(articleId);
    }

    public List<SectionShortDTO> findAllByArticleIdAndLang(UUID articleId, Language language) {
        List<SectionShortDTO> result = new LinkedList<>();
        List<SectionShort> resultList = repository.findAllByArticleIdAndLang(articleId, language.name());
        for (SectionShort sectionShort : resultList) {
            SectionShortDTO dto = new SectionShortDTO();
            dto.setId(sectionShort.getId());
            dto.setKey(sectionShort.getKey());
            dto.setName(sectionShort.getName());
            result.add(dto);
        }
        return result;
    }

    public Map<UUID, List<SectionShortDTO>> findAllByArticleIdListAndLang(List<UUID> articleIds, Language language) {
        List<SectionShort> resultList = repository.findAllByArticleIdListAndLang(articleIds, language.name());
        Map<UUID, List<SectionShortDTO>> resultMap = new LinkedHashMap<>();
        for (SectionShort sectionShort : resultList) {
            UUID articleId = sectionShort.getArticleId();
            SectionShortDTO dto = new SectionShortDTO();
            dto.setId(sectionShort.getId());
            dto.setName(sectionShort.getName());
            dto.setKey(sectionShort.getKey());
            if (!resultMap.containsKey(articleId)) {
                List<SectionShortDTO> dtoList = new LinkedList<>();
                dtoList.add(dto);
                resultMap.put(articleId, dtoList);
                continue;
            }
            List<SectionShortDTO> temp = resultMap.get(articleId);
            temp.add(dto);
            resultMap.put(articleId, temp);
        }
        return resultMap;
    }
}
