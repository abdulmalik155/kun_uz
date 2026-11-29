package kunuz.uz.api.repository.interfaces;

import jakarta.transaction.Transactional;
import kunuz.uz.api.entity.ArticleSectionEntity;
import kunuz.uz.api.entity.SectionEntity;
import kunuz.uz.api.enums.Language;
import kunuz.uz.api.mapper.category.CategoryShort;
import kunuz.uz.api.mapper.section.SectionShort;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ArticleSectionRepository extends CrudRepository<ArticleSectionEntity, Integer> {

    @Transactional
    @Modifying
    @Query(value = "DELETE FROM ArticleSectionEntity AS a WHERE a.articleId = ?1 AND a.sectionId = ?2 ")
    void deleteByArticleAndSectionIds(UUID articleId, Integer sectionId);

    @Transactional
    @Modifying
    @Query(value = "DELETE FROM ArticleSectionEntity AS a WHERE a.articleId = ?1 ")
    void deleteByArticleId(UUID articleId);

    @Query(value = "SELECT sn " +
            " FROM ArticleSectionEntity AS a " +
            " INNER JOIN a.section AS sn " +
            " WHERE a.articleId = ?1 ")
    List<SectionEntity> findAllByArticleId(UUID articleId);

    @Query(value = "SELECT sn.id AS id, " +
            " sn.key AS key, " +
            " sn.nameUz AS name " +
            " FROM ArticleSectionEntity AS a  " +
            " INNER JOIN a.section AS sn" +
            " WHERE a.articleId = ?1")
    List<SectionShort> getAllByArticleIdShort(UUID articleId);

    @Query(value = "SELECT section.id AS id, " +
            " section.key AS key, " +
            " (CASE :lang " +
            "      WHEN 'UZ' THEN section.nameUz " +
            "      WHEN 'RU' THEN section.nameRu " +
            "      WHEN 'EN' THEN section.nameEn " +
            "           ELSE section.nameUz " +
            "      END " +
            ") AS name " +
            " FROM ArticleSectionEntity AS ac " +
            " INNER JOIN ac.section AS section" +
            " WHERE ac.articleId = :article_id ")
    List<SectionShort> findAllByArticleIdAndLang(@Param(value = "article_id") UUID articleId,
                                                  @Param(value = "lang") String language);

    @Query(value = "SELECT ac.articleId AS articleId, " +
            " section.id AS id, " +
            " section.key AS key, " +
            " (CASE :lang " +
            "      WHEN 'UZ' THEN section.nameUz " +
            "      WHEN 'RU' THEN section.nameRu " +
            "      WHEN 'EN' THEN section.nameEn " +
            "           ELSE section.nameUz " +
            "      END " +
            ") AS name " +
            " FROM ArticleSectionEntity AS ac " +
            " INNER JOIN ac.section AS section" +
            " WHERE ac.articleId IN :articleIds ")
    List<SectionShort> findAllByArticleIdListAndLang(@Param(value = "articleIds") List<UUID> articleIds,
                                                     @Param(value = "lang") String language);
}
