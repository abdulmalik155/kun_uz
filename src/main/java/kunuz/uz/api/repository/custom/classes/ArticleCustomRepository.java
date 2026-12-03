package kunuz.uz.api.repository.custom.classes;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import kunuz.uz.api.dto.request.ArticleFilterDTOForModerator;
import kunuz.uz.api.dto.request.ArticleFilterDTOForPublisher;
import kunuz.uz.api.dto.request.profile.ArticleFilterDTO;
import kunuz.uz.api.enums.Language;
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

    public Page<Object[]> filter(ArticleFilterDTO filterDTO, int page, int size, Language language) {
        StringBuilder selectBuilder = new StringBuilder("SELECT a.id, a.title, a.description, att.id, att.path, a.publishedDate, COALESCE(a.viewCount, 0) FROM ArticleEntity AS a ");
        StringBuilder countBuilder = new StringBuilder("SELECT COUNT(a) FROM ArticleEntity AS a ");
        StringBuilder queryBuilder =
                new StringBuilder(
                        " LEFT JOIN AttachEntity AS att ON att.id = a.imageId " +
                "  WHERE a.status = 'PUBLISHED' " +
                                " AND a.publishedDate is not null " +
                                " AND a.visible = TRUE " +
                                " AND a.language = :language ");
        Map<String, Object> parameters = new LinkedHashMap<>();
        parameters.put("language", language);
//   id(uuid),title,description,image(id,url),published_date
        if (filterDTO.getTitle() != null && !filterDTO.getTitle().isBlank()) {
            queryBuilder.append(" AND a.title like :title ");
            parameters.put("title", "%" + filterDTO.getTitle().trim() + "%");
        }
        if (filterDTO.getCategoryId() != null && filterDTO.getCategoryId() > 0) {
            selectBuilder.append(" INNER JOIN ArticleCategoryEntity AS a_c ON a.id = a_c.articleId ");
            countBuilder.append(" INNER JOIN ArticleCategoryEntity AS a_c ON a.id = a_c.articleId ");
            queryBuilder.append(" AND a_c.categoryId = :categoryId ");
            parameters.put("categoryId", filterDTO.getCategoryId());
        }
        if (filterDTO.getRegionId() != null && filterDTO.getRegionId() > 0) {
            selectBuilder.append(" INNER JOIN a.region AS r ");
            countBuilder.append(" INNER JOIN a.region AS r ");
            queryBuilder.append(" AND r.id = :regionId ");
            parameters.put("regionId", filterDTO.getRegionId());
        }
        if (filterDTO.getPublishedDateFrom() != null) {
            queryBuilder.append(" AND a.publishedDate >= :publishedDateFrom ");
            parameters.put("publishedDateFrom", filterDTO.getPublishedDateFrom().atStartOfDay());
        }
        if (filterDTO.getPublishedDateTo() != null) {
            queryBuilder.append(" AND a.publishedDate < :publishedDateTo ");
            parameters.put("publishedDateTo", filterDTO.getPublishedDateTo().plusDays(1).atStartOfDay());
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

        List<Object[]> resultList = selectQuery.getResultList();
        Long totalElements = (Long) countQuery.getSingleResult();
        PageRequest request = PageRequest.of(page, size);
        return new PageImpl<>(resultList, request, totalElements);
    }

    public Page<Object[]> filterForModerator(ArticleFilterDTOForModerator filterDTO, int page, int size, Language language, Long moderatorId) {
        Map<String, Object> parameters = new LinkedHashMap<>();
        StringBuilder selectBuilder = new StringBuilder("SELECT a.id, a.title, a.description, att.id, att.path, a.publishedDate, COALESCE(a.viewCount, 0) FROM ArticleEntity AS a ");
        StringBuilder countBuilder = new StringBuilder("SELECT COUNT(a) FROM ArticleEntity AS a ");
        StringBuilder queryBuilder =
                new StringBuilder(
                        " LEFT JOIN AttachEntity AS att ON att.id = a.imageId " +
                                " INNER JOIN a.moderator AS m " +
                                " WHERE 1 = 1 AND a.language = :language AND m.id = :moderatorId ");
        parameters.put("language", language);
        parameters.put("moderatorId", moderatorId);

        if (filterDTO.getTitle() != null && !filterDTO.getTitle().isBlank()) {
            queryBuilder.append(" AND a.title like :title ");
            parameters.put("title", "%" + filterDTO.getTitle() + "%");
        }
        if (filterDTO.getCategoryId() != null && filterDTO.getCategoryId() > 0) {
            selectBuilder.append(" INNER JOIN ArticleCategoryEntity AS a_c ON a.id = a_c.articleId ");
            countBuilder.append(" INNER JOIN ArticleCategoryEntity AS a_c ON a.id = a_c.articleId ");
            queryBuilder.append(" AND a_c.categoryId = :categoryId ");
            parameters.put("categoryId", filterDTO.getCategoryId());
        }
        if (filterDTO.getRegionId() != null && filterDTO.getRegionId() > 0) {
            selectBuilder.append(" INNER JOIN a.region AS r ");
            countBuilder.append(" INNER JOIN a.region AS r ");
            queryBuilder.append(" AND r.id = :regionId ");
            parameters.put("regionId", filterDTO.getRegionId());
        }
        if (filterDTO.getCreatedDateFrom() != null) {
            queryBuilder.append(" AND a.createdDate >= :createdDateFrom ");
            parameters.put("createdDateFrom", filterDTO.getCreatedDateFrom().atStartOfDay());
        }
        if (filterDTO.getCreatedDateTo() != null) {
            queryBuilder.append(" AND a.createdDate < :createdDateTo ");
            parameters.put("createdDateTo", filterDTO.getCreatedDateTo().plusDays(1).atStartOfDay());
        }
        if (filterDTO.getPublishedDateFrom() != null) {
            queryBuilder.append(" AND a.publishedDate >= :publishedDateFrom ");
            parameters.put("publishedDateFrom", filterDTO.getPublishedDateFrom().atStartOfDay());
        }
        if (filterDTO.getPublishedDateTo() != null) {
            queryBuilder.append(" AND a.publishedDate < :publishedDateTo ");
            parameters.put("publishedDateTo", filterDTO.getPublishedDateTo().plusDays(1).atStartOfDay());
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

        List<Object[]> resultList = selectQuery.getResultList();
        Long totalElements = (Long) countQuery.getSingleResult();
        PageRequest request = PageRequest.of(page, size);
        return new PageImpl<>(resultList, request, totalElements);
    }


    public Page<Object[]> filterForPublisher(ArticleFilterDTOForPublisher filterDTO, int page, int size, Language language) {
        Map<String, Object> parameters = new LinkedHashMap<>();
        StringBuilder selectBuilder = new StringBuilder("SELECT a.id, a.title, a.description, att.id, att.path, a.publishedDate, COALESCE(a.viewCount, 0) FROM ArticleEntity AS a ");
        StringBuilder countBuilder = new StringBuilder("SELECT COUNT(a) FROM ArticleEntity AS a ");
        StringBuilder queryBuilder = new StringBuilder(
                " LEFT JOIN AttachEntity AS att ON att.id = a.imageId " +
                        " WHERE 1 = 1 AND a.language = :language ");
        parameters.put("language", language);

        if (filterDTO.getTitle() != null && !filterDTO.getTitle().isBlank()) {
            queryBuilder.append(" AND a.title like :title ");
            parameters.put("title", "%" + filterDTO.getTitle() + "%");
        }
        if (filterDTO.getCategoryId() != null && filterDTO.getCategoryId() > 0) {
            selectBuilder.append(" INNER JOIN ArticleCategoryEntity AS a_c ON a.id = a_c.articleId ");
            countBuilder.append(" INNER JOIN ArticleCategoryEntity AS a_c ON a.id = a_c.articleId ");
            queryBuilder.append(" AND a_c.categoryId = :categoryId ");
            parameters.put("categoryId", filterDTO.getCategoryId());
        }
        if (filterDTO.getRegionId() != null && filterDTO.getRegionId() > 0) {
            selectBuilder.append(" INNER JOIN a.region AS r ");
            countBuilder.append(" INNER JOIN a.region AS r ");
            queryBuilder.append(" AND r.id = :regionId ");
            parameters.put("regionId", filterDTO.getRegionId());
        }
        if (filterDTO.getCreatedDateFrom() != null) {
            queryBuilder.append(" AND a.createdDate  >= :createdDateFrom ");
            parameters.put("createdDateFrom", filterDTO.getCreatedDateFrom().atStartOfDay());
        }
        if (filterDTO.getCreatedDateTo() != null) {
            queryBuilder.append(" AND a.createdDate  < :createdDateTo ");
            parameters.put("createdDateTo", filterDTO.getCreatedDateTo().plusDays(1).atStartOfDay());
        }
        if (filterDTO.getPublishedDateFrom() != null) {
            queryBuilder.append(" AND a.publishedDate  >= :publishedDateFrom ");
            parameters.put("publishedDateFrom", filterDTO.getPublishedDateFrom().atStartOfDay());
        }
        if (filterDTO.getPublishedDateTo() != null) {
            queryBuilder.append(" AND a.publishedDate  < :publishedDateTo ");
            parameters.put("publishedDateTo", filterDTO.getPublishedDateTo().plusDays(1).atStartOfDay());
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

        List<Object[]> resultList = selectQuery.getResultList();
        Long totalElements = (Long) countQuery.getSingleResult();
        PageRequest request = PageRequest.of(page, size);
        return new PageImpl<>(resultList, request, totalElements);
    }
}
