package kunuz.uz.api.repository.custom.classes;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import kunuz.uz.api.dto.request.ArticleFilterDTOForModerator;
import kunuz.uz.api.dto.request.ArticleFilterDTOForPublisher;
import kunuz.uz.api.dto.request.profile.ArticleFilterDTO;
import kunuz.uz.api.entity.ArticleEntity;
import kunuz.uz.api.enums.Language;
import kunuz.uz.api.mapper.article.ArticleShortMapper;
import kunuz.uz.api.util.SecurityUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
public class ArticleCustomRepository {

    @Autowired
    private EntityManager entityManager;

    public Page<ArticleEntity> filter(ArticleFilterDTO filterDTO, int page, int size, Language language) {
        StringBuilder selectBuilder = new StringBuilder("SELECT a FROM ArticleEntity AS a ");
        StringBuilder countBuilder = new StringBuilder("SELECT COUNT(a) FROM ArticleEntity AS a");
        StringBuilder queryBuilder = new StringBuilder(" WHERE a.status = 'PUBLISHED' AND a.visible = TRUE AND a.language = :language ");
        Map<String, Object> parameters = new LinkedHashMap<>();
        parameters.put("language", language);

        if (filterDTO.getTitle() != null && !filterDTO.getTitle().isBlank()) {
            queryBuilder.append(" AND LOWER(a.title) like LOWER(:title) ");
            parameters.put("title", "%" + filterDTO.getTitle() + "%");
        }
        if (filterDTO.getCategoryId() != null && filterDTO.getCategoryId() > 0) {
            selectBuilder.append(" INNER JOIN a.categoryList AS c ");
            countBuilder.append(" INNER JOIN a.categoryList AS c ");
            queryBuilder.append(" AND c.categoryId = :categoryId ");
            parameters.put("categoryId", filterDTO.getCategoryId());
        }
        if (filterDTO.getRegionId() != null && filterDTO.getRegionId() > 0) {
            selectBuilder.append(" INNER JOIN a.region AS r ");
            countBuilder.append(" INNER JOIN a.region AS r ");
            queryBuilder.append(" AND r.id = :regionId ");
            parameters.put("regionId", filterDTO.getRegionId());
        }
        if (filterDTO.getPublishedDateFrom() != null) {
            queryBuilder.append(" AND CAST(a.publishedDate AS DATE) >= :publishedDateFrom ");
            parameters.put("publishedDateFrom", filterDTO.getPublishedDateFrom());
        }
        if (filterDTO.getPublishedDateTo() != null) {
            queryBuilder.append(" AND CAST(a.publishedDate AS DATE) <= :publishedDateTo ");
            parameters.put("publishedDateTo", filterDTO.getPublishedDateTo());
        }

        countBuilder.append(queryBuilder);
        queryBuilder.append(" ORDER BY a.publishedDate DESC ");
        selectBuilder.append(queryBuilder);

        Query selectQuery = entityManager.createQuery(selectBuilder.toString());
        selectQuery.setFirstResult(page * size);
        selectQuery.setMaxResults(size);
        parameters.forEach(selectQuery::setParameter);

        Query countQuery = entityManager.createQuery(countBuilder.toString());
        parameters.forEach(countQuery::setParameter);

        List<ArticleEntity> resultList = selectQuery.getResultList();
        Long totalElements = (Long) countQuery.getSingleResult();
        PageRequest request = PageRequest.of(page, size);
        return new PageImpl<>(resultList, request, totalElements);
    }

    public Page<ArticleEntity> filterForModerator(ArticleFilterDTOForModerator filterDTO, int page, int size, Language language) {
        Map<String, Object> parameters = new LinkedHashMap<>();
        StringBuilder selectBuilder = new StringBuilder("SELECT a FROM ArticleEntity AS a ");
        StringBuilder countBuilder = new StringBuilder("SELECT COUNT(a) FROM ArticleEntity AS a ");
        StringBuilder queryBuilder = new StringBuilder(" INNER JOIN a.moderator AS m WHERE 1 = 1 ");
        queryBuilder.append(" AND a.language = :language ");
        parameters.put("language", language);
        queryBuilder.append(" AND m.id = :moderatorId ");
        parameters.put("moderatorId", SecurityUtil.currentUserId());

        if (filterDTO.getTitle() != null && !filterDTO.getTitle().isBlank()) {
            queryBuilder.append(" AND LOWER(a.title) like LOWER(:title) ");
            parameters.put("title", "%" + filterDTO.getTitle() + "%");
        }
        if (filterDTO.getCategoryId() != null && filterDTO.getCategoryId() > 0) {
            selectBuilder.append(" INNER JOIN a.categoryList AS c ");
            countBuilder.append(" INNER JOIN a.categoryList AS c ");
            queryBuilder.append(" AND c.categoryId = :categoryId ");
            parameters.put("categoryId", filterDTO.getCategoryId());
        }
        if (filterDTO.getRegionId() != null && filterDTO.getRegionId() > 0) {
            selectBuilder.append(" INNER JOIN a.region AS r ");
            countBuilder.append(" INNER JOIN a.region AS r ");
            queryBuilder.append(" AND r.id = :regionId ");
            parameters.put("regionId", filterDTO.getRegionId());
        }
        if (filterDTO.getCreatedDateFrom() != null) {
            queryBuilder.append(" AND CAST(a.createdDate AS DATE) >= :createdDateFrom ");
            parameters.put("createdDateFrom", filterDTO.getCreatedDateFrom());
        }
        if (filterDTO.getCreatedDateTo() != null) {
            queryBuilder.append(" AND CAST(a.createdDate AS DATE) <= :createdDateTo ");
            parameters.put("createdDateTo", filterDTO.getCreatedDateTo());
        }
        if (filterDTO.getPublishedDateFrom() != null) {
            queryBuilder.append(" AND CAST(a.publishedDate AS DATE) >= :publishedDateFrom ");
            parameters.put("publishedDateFrom", filterDTO.getPublishedDateFrom());
        }
        if (filterDTO.getPublishedDateTo() != null) {
            queryBuilder.append(" AND CAST(a.publishedDate AS DATE) <= :publishedDateTo ");
            parameters.put("publishedDateTo", filterDTO.getPublishedDateTo());
        }
        if (filterDTO.getStatus() != null) {
            queryBuilder.append(" AND a.status = :status ");
            parameters.put("status", filterDTO.getStatus());
        }

        countBuilder.append(queryBuilder);
        queryBuilder.append(" ORDER BY a.createdDate DESC ");
        selectBuilder.append(queryBuilder);

        Query selectQuery = entityManager.createQuery(selectBuilder.toString());
        selectQuery.setFirstResult(page * size);
        selectQuery.setMaxResults(size);
        parameters.forEach(selectQuery::setParameter);

        Query countQuery = entityManager.createQuery(countBuilder.toString());
        parameters.forEach(countQuery::setParameter);

        List<ArticleEntity> resultList = selectQuery.getResultList();
        Long totalElements = (Long) countQuery.getSingleResult();
        PageRequest request = PageRequest.of(page, size);
        return new PageImpl<>(resultList, request, totalElements);
    }


    public Page<ArticleEntity> filterForPublisher(ArticleFilterDTOForPublisher filterDTO, int page, int size, Language language) {
        Map<String, Object> parameters = new LinkedHashMap<>();
        StringBuilder selectBuilder = new StringBuilder("SELECT a FROM ArticleEntity AS a ");
        StringBuilder countBuilder = new StringBuilder("SELECT COUNT(a) FROM ArticleEntity AS a ");
        StringBuilder queryBuilder = new StringBuilder(" WHERE 1 = 1 ");
        queryBuilder.append(" AND a.language = :language ");
        parameters.put("language", language);

        if (filterDTO.getTitle() != null && !filterDTO.getTitle().isBlank()) {
            queryBuilder.append(" AND LOWER(a.title) like LOWER(:title) ");
            parameters.put("title", "%" + filterDTO.getTitle() + "%");
        }
        if (filterDTO.getCategoryId() != null && filterDTO.getCategoryId() > 0) {
            selectBuilder.append(" INNER JOIN a.categoryList AS c ");
            countBuilder.append(" INNER JOIN a.categoryList AS c ");
            queryBuilder.append(" AND c.categoryId = :categoryId ");
            parameters.put("categoryId", filterDTO.getCategoryId());
        }
        if (filterDTO.getRegionId() != null && filterDTO.getRegionId() > 0) {
            selectBuilder.append(" INNER JOIN a.region AS r ");
            countBuilder.append(" INNER JOIN a.region AS r ");
            queryBuilder.append(" AND r.id = :regionId ");
            parameters.put("regionId", filterDTO.getRegionId());
        }
        if (filterDTO.getCreatedDateFrom() != null) {
            queryBuilder.append(" AND CAST(a.createdDate AS DATE) >= :createdDateFrom ");
            parameters.put("createdDateFrom", filterDTO.getCreatedDateFrom());
        }
        if (filterDTO.getCreatedDateTo() != null) {
            queryBuilder.append(" AND CAST(a.createdDate AS DATE) <= :createdDateTo ");
            parameters.put("createdDateTo", filterDTO.getCreatedDateTo());
        }
        if (filterDTO.getPublishedDateFrom() != null) {
            queryBuilder.append(" AND CAST(a.publishedDate AS DATE) >= :publishedDateFrom ");
            parameters.put("publishedDateFrom", filterDTO.getPublishedDateFrom());
        }
        if (filterDTO.getPublishedDateTo() != null) {
            queryBuilder.append(" AND CAST(a.publishedDate AS DATE) <= :publishedDateTo ");
            parameters.put("publishedDateTo", filterDTO.getPublishedDateTo());
        }
        if (filterDTO.getModeratorId() != null && filterDTO.getModeratorId() > 0) {
            selectBuilder.append(" INNER JOIN a.moderator AS m ");
            countBuilder.append(" INNER JOIN a.moderator AS m ");
            queryBuilder.append(" AND m.id = :moderatorId ");
            parameters.put("moderatorId", filterDTO.getModeratorId());
        }
        if (filterDTO.getPublisherId() != null && filterDTO.getPublisherId() > 0) {
            selectBuilder.append(" INNER JOIN a.publisher AS p ");
            countBuilder.append(" INNER JOIN a.publisher AS p ");
            queryBuilder.append(" AND p.id = :publisherId ");
            parameters.put("publisherId", filterDTO.getPublisherId());
        }
        if (filterDTO.getStatus() != null) {
            queryBuilder.append(" AND a.status = :status ");
            parameters.put("status", filterDTO.getStatus());
        }

        countBuilder.append(queryBuilder);
        queryBuilder.append(" ORDER BY a.createdDate DESC ");
        selectBuilder.append(queryBuilder);

        Query selectQuery = entityManager.createQuery(selectBuilder.toString());
        selectQuery.setFirstResult(page * size);
        selectQuery.setMaxResults(size);
        parameters.forEach(selectQuery::setParameter);

        Query countQuery = entityManager.createQuery(countBuilder.toString());
        parameters.forEach(countQuery::setParameter);

        List<ArticleEntity> resultList = selectQuery.getResultList();
        Long totalElements = (Long) countQuery.getSingleResult();
        PageRequest request = PageRequest.of(page, size);
        return new PageImpl<>(resultList, request, totalElements);
    }
}
