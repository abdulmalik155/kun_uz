package kunuz.uz.api.repository.interfaces;

import jakarta.transaction.Transactional;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import kunuz.uz.api.dto.request.RegionRequestDTO;
import kunuz.uz.api.entity.RegionEntity;
import kunuz.uz.api.mapper.region.RegionShort;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface RegionRepository  extends CrudRepository<RegionEntity, Integer>, PagingAndSortingRepository<RegionEntity, Integer> {

    @Query(value = "SELECT r " +
            "FROM RegionEntity AS r " +
            "WHERE r.visible = TRUE " +
            "ORDER BY r.createdDate DESC")
    List<RegionEntity> allSortedByCreatedDate();

    @Query(value =
            "SELECT r.id AS id, r.key AS key, " +
            "(CASE ?1 " +
                "WHEN 'UZ' THEN r.nameUz " +
                "WHEN 'RU' THEN r.nameRu " +
                "WHEN 'EN' THEN r.nameEn " +
                "ELSE r.nameUz " +
            "END) AS name " +
            "FROM RegionEntity AS r " +
            "WHERE r.visible = TRUE")
    List<RegionShort> getByLanguage(String language);

    @Transactional
    @Modifying
    @Query(value =
            "UPDATE RegionEntity AS r " +
                    "SET r.visible = FALSE, " +
                    " r.deletedDate = ?2 " +
                    "WHERE r.id = ?1")
    void updateVisibleById(Integer id, LocalDateTime deletedDate);

    boolean existsByKeyAndVisibleTrue(String key);

    boolean existsByOrderNumberAndVisibleTrue(Integer orderNumber);

    boolean existsByIdAndAdminIdAndVisibleTrue(Integer id, Long adminId);

    boolean existsByKeyAndVisibleTrueAndIdNot(String key, Integer regionId);

    boolean existsByOrderNumberAndVisibleTrueAndIdNot(Integer orderNumber, Integer regionId);


}
