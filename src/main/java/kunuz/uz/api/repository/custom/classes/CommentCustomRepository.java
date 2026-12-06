package kunuz.uz.api.repository.custom.classes;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import kunuz.uz.api.dto.request.CommentFilterDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
public class CommentCustomRepository {

    @Autowired
    private EntityManager entityManager;

    // Integer id,
//        LocalDateTime createdDate,
//        LocalDateTime updatedDate,
//        ProfileShortDTO profile,
//        String content,
//        ArticleShortDTO article,
//        Integer replyId,
//        Boolean visible,
//        Long likeCount,
//        Long dislikeCount
    public Page<Object[]> filter(int page, int size, CommentFilterDTO dto) {
        Map<String, Object> parameters = new LinkedHashMap<>();
        StringBuilder selectBuilder = new StringBuilder("""
                SELECT c.id,
                c.createdDate,
                c.updatedDate,
                p.id,
                p.name,
                p.surname,
                p.photoId,
                c.content,
                a.id,
                a.title,
                c.replyId,
                c.visible,
                c.likeCount,
                c.dislikeCount
                FROM CommentEntity AS c
                """);
        StringBuilder countBuilder = new StringBuilder("""
                SELECT COUNT(c)
                FROM CommentEntity AS c
                """);
        StringBuilder queryBuilder = new StringBuilder("""
                LEFT JOIN ProfileEntity AS p ON p.id = c.profileId
                LEFT JOIN ArticleEntity AS a ON a.id = c.articleId
                WHERE 1 = 1
                """);

        if (dto.id() != null) {
            queryBuilder.append(" AND c.id = :id ");
            parameters.put("id", dto.id());
        }
        if (dto.profileId() != null) {
            queryBuilder.append(" AND c.profileId = :profileId ");
            parameters.put("profileId", dto.profileId());
        }
        if (dto.articleId() != null) {
            queryBuilder.append(" AND c.articleId = :articleId ");
            parameters.put("articleId", dto.articleId());
        }
        if (dto.createdDateFrom() != null) {
            queryBuilder.append(" AND c.createdDate >= :createdDateFrom ");
            parameters.put("createdDateFrom", dto.createdDateFrom().atStartOfDay());
        }
        if (dto.createdDateTo() != null) {
            queryBuilder.append(" AND c.createdDate < :createdDateTo");
            parameters.put("createdDateTo", dto.createdDateTo().plusDays(1).atStartOfDay());
        }
        countBuilder.append(queryBuilder);
        queryBuilder.append(" ORDER BY c.createdDate DESC ");
        selectBuilder.append(queryBuilder);

        Query selectQuery = entityManager.createQuery(selectBuilder.toString());
        selectQuery.setFirstResult(page * size);
        selectQuery.setMaxResults(size);
        parameters.forEach(selectQuery::setParameter);

        Query countQuery = entityManager.createQuery(countBuilder.toString());
        parameters.forEach(countQuery::setParameter);

        List<Object[]> resultList = selectQuery.getResultList();
        Long totalElements = (Long) countQuery.getSingleResult();
        PageRequest request = PageRequest.of(page,size);
        return new PageImpl<>(resultList, request, totalElements);
    }
}
