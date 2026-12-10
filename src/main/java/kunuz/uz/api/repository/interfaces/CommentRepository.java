package kunuz.uz.api.repository.interfaces;

import jakarta.transaction.Transactional;
import kunuz.uz.api.entity.CommentEntity;
import kunuz.uz.api.enums.Language;
import kunuz.uz.api.enums.ProfileRole;
import kunuz.uz.api.mapper.comment.CommentShortMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CommentRepository extends CrudRepository<CommentEntity, Integer>, PagingAndSortingRepository<CommentEntity, Integer> {

    @Query(value = """
            SELECT c.id AS id,
                    c.createdDate AS createdDate,
                    c.updatedDate AS updatedDate,
                    c.content AS content,
                    p.id AS profileId,
                    p.name AS profileName,
                    p.surname AS profileSurname,
                    p.photoId AS profilePhotoId
            FROM CommentEntity AS c
            INNER JOIN ProfileEntity AS p ON p.id = c.profileId
            WHERE c.articleId = ?1 AND c.visible = TRUE
            ORDER BY c.createdDate DESC
            """)
    List<CommentShortMapper> findAllByArticleId(UUID articleId);

    @Modifying
    @Transactional
    @Query(value = """
            UPDATE CommentEntity AS c
            SET c.content = :content, c.updatedDate = :updatedDate
            WHERE c.id = :commentId
            AND c.profileId = :profileId
            AND c.visible = TRUE
            AND c.articleId = :articleId""")
    int updateComment(@Param("content") String content,
                      @Param("articleId") UUID articleId,
                      @Param("profileId") Long profileId,
                      @Param("commentId") Integer commentId,
                      @Param("updatedDate") LocalDateTime updatedDate);

    @Modifying
    @Transactional
    @Query(value = """
            UPDATE CommentEntity AS c
            SET c.visible = false,
            c.deletedDate = :deletedDate,
            c.deletedById = :profileId
            WHERE c.id = :commentId
            AND c.visible = TRUE
            AND (c.profileId = :profileId
                        OR
                        :profileId
                        IN
                        (SELECT p.id FROM ProfileEntity AS p
                        INNER JOIN ProfileRoleEntity AS pr ON pr.profileId = p.id
                        WHERE pr.role = :role AND p.visible = TRUE))""")
    int deleteByIdAndProfileId(@Param("commentId") Integer commentId,
                               @Param("profileId") Long profileId,
                               @Param("deletedDate") LocalDateTime deletedDate,
                               @Param("role") ProfileRole role);

    @Query(value = """
            SELECT c.id AS id,
            c.content AS cotent,
            c.createdDate AS createdDate,
            c.updatedDate AS updatedDate,
            p.id AS profileId,
            p.name AS profileName,
            p.surname AS profileSurname,
            p.photoId AS profilePhotoId,
            a.id AS articleId,
            a.title AS articleTitle,
            c.replyId AS replyId
            FROM CommentEntity AS c
            INNER JOIN ArticleEntity AS a ON a.id = c.articleId
            INNER JOIN ProfileEntity AS p ON c.profileId = p.id
            WHERE c.articleId = :articleId
            AND a.language = :language
            """)
    Page<CommentShortMapper> findAllByArticleId(UUID articleId, PageRequest request, Language language);

    @Query(value = """
            SELECT c.id AS id,
            c.content AS content,
            c.createdDate AS createdDate,
            c.updatedDate AS updatedDate,
            p.id AS profileId,
            p.name AS profileName,
            p.surname AS profileSurname,
            p.photoId AS profilePhotoId
            FROM CommentEntity AS c
            INNER JOIN ProfileEntity AS p ON p.id = c.profileId
            WHERE c.replyId = ?1
            AND c.visible = TRUE
            ORDER BY c.createdDate DESC""")
    List<CommentShortMapper> findAllByCommentId(Integer commentId);

    @Query(value = """
            SELECT c.id AS id,
            c.content AS content,
            c.createdDate AS createdDate,
            c.updatedDate AS updatedDate,
            p.id AS profileId,
            p.name AS profileName,
            p.surname AS profileSurname,
            p.photoId AS profilePhotoId,
            c.articleId AS articleId,
            c.replyId AS replyId,
            c.visible AS visible,
            c.likeCount AS likeCount,
            c.dislikeCount AS dislikeCount
            FROM CommentEntity AS c
            INNER JOIN ProfileEntity AS p ON p.id = c.profileId
            WHERE c.articleId = ?1
            AND c.visible = TRUE
            ORDER BY c.createdDate DESC""")
    List<CommentShortMapper> findAllByArticleIdFull(UUID articleId);

    Optional<CommentEntity> findByIdAndVisibleTrue(Integer id);
}
