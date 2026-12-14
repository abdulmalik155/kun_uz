package kunuz.uz.api.repository.interfaces;


import jakarta.transaction.Transactional;
import kunuz.uz.api.entity.ProfileEntity;
import kunuz.uz.api.enums.ProfileRole;
import kunuz.uz.api.mapper.profile.ProfileShort;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface ProfileRepository extends CrudRepository<ProfileEntity, Long>, PagingAndSortingRepository<ProfileEntity, Long> {


    @Query(value = "SELECT p FROM ProfileEntity AS p WHERE p.username = ?1 AND p.visible = TRUE")
    Optional<ProfileEntity> findByUsernameAndVisibleTrue(String username);

    @Query(value = "SELECT p FROM ProfileEntity AS p INNER JOIN FETCH p.roleList WHERE p.username = ?1 AND p.visible = TRUE")
    Optional<ProfileEntity> findByUsernameWithRoles(String username);

    @Transactional
    @Modifying
    @Query(value = "UPDATE ProfileEntity AS p SET p.visible = FALSE, p.deletedDate = ?2 WHERE p.id = ?1")
    void updateVisibleById(Long id, LocalDateTime deletedDate);

    @Query(value = "SELECT p FROM ProfileEntity AS p WHERE p.visible = TRUE AND p.adminId = ?1 ")
    Page<ProfileEntity> findAll(Long adminId, Pageable pageable);

    Optional<ProfileEntity> findByIdAndVisibleTrue(Long id);

    @Query(value = "SELECT p.id AS id, p.name AS name, " +
            " p.surname AS surname, " +
            " p.photoId AS photoId " +
            " FROM ProfileEntity AS p " +
            " INNER JOIN p.roleList AS rL " +
            " WHERE p.id = ?1 " +
            " AND p.visible = TRUE " +
            " AND rL.role = ?2 " +
            " AND p.status = 'ACTIVE' ")
    Optional<ProfileShort> findByIdShort(Long id, ProfileRole role);

    @Modifying
    @Transactional
    @Query(value = """
            UPDATE ProfileEntity AS p
            SET p.updatedDate = :updatedDate,
            p.photoId = :fileId
            WHERE p.id = :profileId AND p.visible = TRUE
            """)
    void updatePhotoById(@Param(value = "profileId") Long profileId,
                         @Param(value = "fileId") String fileId,
                         @Param(value = "updatedDate") LocalDateTime updatedDate);
}
