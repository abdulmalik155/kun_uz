package kunuz.uz.api.repository.interfaces;

import jakarta.transaction.Transactional;
import kunuz.uz.api.entity.ArticleEntity;
import kunuz.uz.api.enums.ArticleStatus;
import kunuz.uz.api.enums.Language;
import kunuz.uz.api.mapper.article.ArticleFullMapper;
import kunuz.uz.api.mapper.article.ArticleShortMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ArticleRepository extends CrudRepository<ArticleEntity, UUID>, PagingAndSortingRepository<ArticleEntity, UUID> {

    @Transactional
    @Modifying
    @Query(value = "UPDATE ArticleEntity AS a SET a.visible = FALSE, a.deletedBy = ?2, a.deletedDate = ?3 WHERE a.id = ?1")
    void updateVisibleById(UUID id, Long moderatorId, LocalDateTime deletedDate);

    @Query(value = "SELECT a " +
            " FROM ArticleEntity AS a " +
            " WHERE a.moderatorId = :moderator_id AND " +
            " a.regionId = :region_id AND " +
            " lower(a.title) = lower(:title_new) AND " +
            " lower(a.description) = lower(:description_new) AND " +
            " lower(a.content) = lower(:content_new) AND " +
            " a.visible = TRUE AND " +
            " cast(a.createdDate AS DATE) = CURRENT_DATE")
    Optional<ArticleEntity> findDuplicate(@Param("moderator_id") Long moderatorId,
                                          @Param("region_id") Integer regionId,
                                          @Param("title_new") String title,
                                          @Param("description_new") String description,
                                          @Param("content_new") String content);


    @Query(value = "SELECT a " +
            " FROM ArticleEntity AS a " +
            " WHERE a.id = ?1 " +
            " AND a.visible = TRUE")
    Optional<ArticleEntity> findByIdVisibleTrue(UUID id);

    @Query(value = "SELECT a.id AS id, " +
            " a.title AS title, " +
            " a.description AS description," +
            " attach.id AS imageId, " +
            " attach.path AS imagePath, " +
            " a.publishedDate AS publishedDate " +
            " FROM ArticleEntity AS a " +
            " INNER JOIN a.sectionList AS s " +
            " LEFT JOIN AttachEntity AS attach ON attach.id = a.imageId " +
            " WHERE s.sectionId = :sectionId " +
            " AND a.language = :language " +
            " AND a.visible = TRUE " +
            " AND a.status = 'PUBLISHED'")
    Page<ArticleShortMapper> findLastNBySectionId(@Param("sectionId") Integer sectionId,
                                                  @Param("language") Language language,
                                                  Pageable request);

    @Query(value = """
            SELECT a.id AS id,
            a.title AS title,
            a.description AS description,
            attach.id AS imageId,
            attach.path AS imagePath,
            a.publishedDate AS publishedDate
            FROM ArticleEntity AS a
            LEFT JOIN AttachEntity AS attach ON attach.id = a.imageId
            WHERE a.status = 'PUBLISHED'
            AND a.visible = TRUE
            AND a.id NOT IN ?1
            AND a.language = :language""")
    Page<ArticleShortMapper> findLast12Except(@Param("articleIds") List<UUID> articleIds,
                                              @Param("language") Language language,
                                              Pageable request);

    //      id(uuid),title,description,image(id,url),published_date

    @Query(value = "SELECT a.id AS id, " +
            " a.title AS title, " +
            " a.description AS description," +
            " attach.id AS imageId, " +
            " attach.path AS imagePath, " +
            " a.publishedDate AS publishedDate " +
            " FROM ArticleEntity AS a " +
            " INNER JOIN ArticleCategoryEntity AS ac ON ac.articleId = a.id " +
            " LEFT JOIN AttachEntity AS attach ON attach.id = a.imageId " +
            " WHERE ac.categoryId = :categoryId " +
            " AND a.language = :language " +
            " AND a.visible = TRUE " +
            " AND a.status = 'PUBLISHED'")
    Page<ArticleShortMapper> findLastNByCategoryId(@Param("categoryId") Integer categoryId,
                                                   @Param("language") Language language,
                                                   Pageable request);


    @Query(value = "SELECT a.id AS id, " +
            " a.title AS title, " +
            " a.description AS description, " +
            " a.content AS content, " +
            " a.sharedCount AS sharedCount, " +
            " a.publishedDate AS publishedDate, " +
            " a.viewCount AS viewCount, " +
            " a.likeCount AS likeCount " +
            " FROM ArticleEntity AS a " +
            " INNER JOIN a.region AS r " +
            " WHERE r.id = :regionId " +
            " AND a.language = :language " +
            " AND a.visible = TRUE " +
            " AND a.status = 'PUBLISHED'")
    Page<ArticleFullMapper> findLastNByRegionId(@Param("regionId") Integer regionId,
                                                @Param("language") Language language,
                                                Pageable request);

    @Query(value = """
            SELECT a.id AS id,
            a.title AS title,
            a.description AS description,
            a.content AS content,
            att.id AS imageId,
            att.path AS imagePath,
            a.shared_count AS sharedCount,
            r.id AS regionId,
            r.key AS regionKey,
            (CASE :language
                   WHEN 'UZ' THEN r.name_uz
                   WHEN 'RU' THEN r.name_ru
                   WHEN 'EN' THEN r.name_en
                   ELSE r.name_uz
            END)
            AS regionName,
                           (SELECT json_agg(
                                        jsonb_build_object(
                                        'id', c.id,
                                        'key', c.key,
                                        'name', (CASE :language
                                                       WHEN 'UZ' THEN c.name_uz
                                                       WHEN 'RU' THEN c.name_ru
                                                       WHEN 'EN' THEN c.name_en
                                                       ELSE c.name_uz
                                                       END)
                                        ))
                           FROM article_category AS ac
                           INNER JOIN category AS c ON ac.category_id = c.id
                           WHERE a.id = ac.article_id)
            AS categoryJson,
                           (SELECT json_agg(
                                        jsonb_build_object(
                                        'id', s.id,
                                        'key', s.key,
                                        'name', (CASE :language
                                                       WHEN 'UZ' THEN s.name_uz
                                                       WHEN 'RU' THEN s.name_ru
                                                       WHEN 'EN' THEN s.name_en
                                                       ELSE s.name_uz
                                                       END)
                                        ))
                           FROM article_section AS a_s
                           INNER JOIN section AS s ON a_s.section_id = s.id
                           WHERE a.id = a_s.article_id)
            AS sectionJson,
                           (SELECT json_agg(
                                        jsonb_build_object(
                                        'id', t.id,
                                        'name',t.name))
                           FROM article_tag AS a_t
                           INNER JOIN tag AS t ON a_t.tag_id = t.id
                           WHERE a.id = a_t.article_id)
            AS tagJson,
            m.id AS moderatorId,
            m.name AS moderatorName,
            m.surname AS moderatorSurname,
            m.photo_id AS moderatorPhotoId,
            a.published_date AS publishedDate,
            a.view_count AS viewCount,
            a.like_count AS likeCount
            FROM article AS a
            INNER JOIN region AS r ON a.region_id = r.id
            INNER JOIN profile AS m ON a.moderator_id = m.id
            LEFT JOIN attach AS att ON att.id = a.image_id
            WHERE r.id = :regionId
            AND a.language = :language
            AND a.visible = TRUE
            AND a.status = 'PUBLISHED'""",
            countQuery = """
                            SELECT COUNT(*) FROM article AS a
                            INNER JOIN profile p on a.moderator_id = p.id
                            INNER JOIN region r ON a.region_id = r.id
                             WHERE r.id = :regionId
                                AND a.language = :language
                                AND a.visible = TRUE
                                AND a.status = 'PUBLISHED'
                    """, nativeQuery = true)
    Page<ArticleFullMapper> findLastNByRegionIdNative(@Param("regionId") Integer regionId,
                                                      @Param("language") String language,
                                                      Pageable request);

    @Query(value = "SELECT a.id AS id, " +
            " a.title AS title, " +
            " a.description AS description," +
            " attach.id AS imageId, " +
            " attach.path AS imagePath, " +
            " a.publishedDate AS publishedDate " +
            " FROM ArticleEntity AS a " +
            " INNER JOIN ArticleTagEntity AS articleTag ON articleTag.articleId = a.id " +
            " INNER JOIN TagEntity AS tag ON articleTag.tagId = tag.id " +
            " LEFT JOIN AttachEntity AS attach ON attach.id = a.imageId " +
            " WHERE a.visible = TRUE " +
            " AND a.language = :language " +
            " AND tag.name = :tagName ")
    Page<ArticleShortMapper> findLastNByTagName(@Param("tagName") String tagName,
                                                @Param("language") Language language, Pageable request);

    ArticleEntity findByIdAndModeratorId(UUID articleId, Long moderatorId);

    @Query(value = "SELECT a.id AS id, " +
            " a.title AS title, " +
            " a.description AS description," +
            " attach.id AS imageId, " +
            " attach.path AS imagePath, " +
            " a.publishedDate AS publishedDate " +
            " FROM ArticleEntity AS a " +
            " INNER JOIN a.sectionList AS s " +
            " LEFT JOIN AttachEntity AS attach ON attach.id = a.imageId " +
            " WHERE a.status = 'PUBLISHED' " +
            " AND a.visible = TRUE " +
            " AND a.id <> :articleId " +
            " AND a.language = :language " +
            " AND s.sectionId = :sectionId ")
    Page<ArticleShortMapper> findLast4BySectionIdExcept(@Param("sectionId") Integer sectionId,
                                                        @Param("articleId") UUID articleId,
                                                        @Param("language") Language language,
                                                        PageRequest request);

    @Modifying
    @Transactional
    @Query(value = """
            UPDATE ArticleEntity AS a
            SET a.viewCount = COALESCE(a.viewCount,0) + 1
            WHERE a.id = ?1
            """)
    int increaseViewCount(UUID articleId);


    @Modifying
    @Transactional
    @Query(value = """
            UPDATE ArticleEntity AS a
            SET a.sharedCount = COALESCE(a.sharedCount,0) + 1
            WHERE a.id = ?1
            """)
    int increaseShareCount(UUID articleId);

    @Query(value = "SELECT a.id AS id, " +
            " a.title AS title, " +
            " a.description AS description, " +
            " attach.id AS imageId, " +
            " attach.path AS imagePath, " +
            " a.publishedDate AS publishedDate," +
            " a.viewCount AS viewCount " +
            " FROM ArticleEntity AS a " +
            " LEFT JOIN AttachEntity AS attach ON attach.id = a.imageId " +
            " WHERE a.id <> ?1 " +
            " AND a.language = ?2 " +
            " AND a.visible = TRUE " +
            " AND a.status = 'PUBLISHED' " +
            " ORDER BY a.viewCount DESC, a.publishedDate DESC " +
            " LIMIT 4")
    List<ArticleShortMapper> find4MostReadExcept(UUID articleId, Language language);

    @Query(value = """
            SELECT a.id AS id,
            a.title AS title,
            a.description AS description,
            a.content AS content,
            att.id AS imageId,
            att.path AS imagePath,
            a.shared_count AS sharedCount,
            r.id AS regionId,
            r.key AS regionKey,
            (CASE :language
                   WHEN 'UZ' THEN r.name_uz
                   WHEN 'RU' THEN r.name_ru
                   WHEN 'EN' THEN r.name_en
                   ELSE r.name_uz
            END)
            AS regionName,
                           (SELECT json_agg(
                                        jsonb_build_object(
                                        'id', c.id,
                                        'key', c.key,
                                        'name', (CASE :language
                                                       WHEN 'UZ' THEN c.name_uz
                                                       WHEN 'RU' THEN c.name_ru
                                                       WHEN 'EN' THEN c.name_en
                                                       ELSE c.name_uz
                                                       END)
                                        ))
                           FROM article_category AS ac
                           INNER JOIN category AS c ON ac.category_id = c.id
                           WHERE a.id = ac.article_id)
            AS categoryJson,
                           (SELECT json_agg(
                                        jsonb_build_object(
                                        'id', s.id,
                                        'key', s.key,
                                        'name', (CASE :language
                                                       WHEN 'UZ' THEN s.name_uz
                                                       WHEN 'RU' THEN s.name_ru
                                                       WHEN 'EN' THEN s.name_en
                                                       ELSE s.name_uz
                                                       END)
                                        ))
                           FROM article_section AS a_s
                           INNER JOIN section AS s ON a_s.section_id = s.id
                           WHERE a.id = a_s.article_id)
            AS sectionJson,
                           (SELECT json_agg(
                                        jsonb_build_object(
                                        'id', t.id,
                                        'name',t.name))
                           FROM article_tag AS a_t
                           INNER JOIN tag AS t ON a_t.tag_id = t.id
                           WHERE a.id = a_t.article_id)
            AS tagJson,
            m.id AS moderatorId,
            m.name AS moderatorName,
            m.surname AS moderatorSurname,
            m.photo_id AS moderatorPhotoId,
            a.published_date AS publishedDate,
            a.view_count AS viewCount,
            a.like_count AS likeCount
            FROM article AS a
            INNER JOIN region AS r ON a.region_id = r.id
            INNER JOIN profile AS m ON a.moderator_id = m.id
            LEFT JOIN attach AS att ON att.id = a.image_id
            WHERE a.id = :articleId
            AND a.language = :language
            AND a.visible = TRUE
            AND a.status = 'PUBLISHED'""", nativeQuery = true)
    Optional<ArticleFullMapper> findByIdAndLang(@Param("articleId") UUID articleId,
                                                @Param("language") String language);

    @Query(value = "SELECT a.id AS id, " +
            " a.title AS title, " +
            " a.description AS description," +
            " attach.id AS imageId, " +
            " attach.path AS imagePath, " +
            " a.publishedDate AS publishedDate, " +
            " pub.id AS publisherId, " +
            " mod.id AS moderatorId," +
            " a.status AS status " +
            " FROM ArticleEntity AS a " +
            " LEFT JOIN  AttachEntity AS attach ON attach.id = a.imageId " +
            " INNER JOIN ProfileEntity AS pub ON pub.id = a.publisherId " +
            " INNER JOIN ProfileEntity AS mod ON mod.id = a.moderatorId " +
            " WHERE a.visible = TRUE " +
            " AND a.id = ?1 ")
    Optional<ArticleShortMapper> findByIdAndVisibleTrue(UUID articleId);


    @Modifying
    @Transactional
    @Query(value = """
                    UPDATE ArticleEntity AS a SET a.status = ?1, a.publisherId = ?2, a.publishedDate = COALESCE(?3, a.publishedDate) WHERE a.id = ?4
            """)
    void updateStatusById(ArticleStatus status, Long publisherId, LocalDateTime now, UUID articleId);

//    @Modifying
//    @Transactional
//    @Query(value = "")
//    int increaseLikeCount(UUID articleId);


//    @Query(value = "SELECT a " +
//            " FROM ArticleEntity AS a " +
//            " INNER JOIN a.categoryList AS category " +
//            " INNER JOIN a.sectionList AS section " +
//            "  " +
//            " WHERE a.id = :articleId AND a.visible = TRUE")
//    Page<ArticleEntity> findLastNByIdAndLang(@Param(value = "articleId") UUID articleId,
//                                             @Param(value = "lang") Language language,
//                                             Pageable request);
}
