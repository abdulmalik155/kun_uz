package kunuz.uz.api.repository.custom.classes;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import kunuz.uz.api.dto.request.profile.ProfileFilterDTO;
import kunuz.uz.api.entity.ProfileEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
public class ProfileCustomRepository {

    @Autowired
    private EntityManager entityManager;

    public Page<Object[]> filter(int page, int size, ProfileFilterDTO dto) {
        StringBuilder selectQueryBuilder = new StringBuilder("""
                select p.id,
                p.name,
                p.surname,
                p.username,
                coalesce((select array_agg(pr.role) within group (order by pr.role asc)
                          from ProfileRoleEntity as pr
                          where p.id = pr.profileId), array()),
                p.createdDate,
                p.status,
                p.photoId
                from ProfileEntity p
                """);
        StringBuilder countQueryBuilder = new StringBuilder("select count(p) from ProfileEntity p ");

        StringBuilder queryBuilder = new StringBuilder(" where 1=1 ");
        Map<String, Object> params = new LinkedHashMap<>();
//        params.put("adminId", adminId);
        if (dto.getName() != null && !dto.getName().isBlank()) {
            queryBuilder.append(" and lower(p.name) like lower(:name)");
            params.put("name", "%" + dto.getName() + "%");
        }
        if (dto.getSurname() != null && !dto.getSurname().isBlank()) {
            queryBuilder.append(" and lower(p.surname) like lower(:surname)");
            params.put("surname", "%" + dto.getSurname() + "%");
        }
        if (dto.getUsername() != null && !dto.getUsername().isBlank()) {
            queryBuilder.append(" and p.username like :username");
            params.put("username", "%" + dto.getUsername() + "%");
        }
        if (dto.getRole() != null) {
            queryBuilder.append(" and exists (select 1 from ProfileRoleEntity as pr where pr.profileId = p.id and pr.role = :role)");
            params.put("role", dto.getRole());
        }
        if (dto.getCreatedDateFrom() != null) {
            queryBuilder.append(" and p.createdDate >= :createdDateFrom");
            params.put("createdDateFrom", dto.getCreatedDateFrom().atStartOfDay());
        }
        if (dto.getCreatedDateTo() != null) {
            queryBuilder.append(" and p.createdDate < :createdDateTo");
            params.put("createdDateTo", dto.getCreatedDateTo().plusDays(1).atStartOfDay());
        }

        countQueryBuilder.append(queryBuilder);
        queryBuilder.append(" order by p.createdDate desc");
        selectQueryBuilder.append(queryBuilder);

        Query selectQuery = entityManager.createQuery(selectQueryBuilder.toString());
        selectQuery.setFirstResult(page * size);
        selectQuery.setMaxResults(size);
        params.forEach(selectQuery::setParameter);

        Query countQuery = entityManager.createQuery(countQueryBuilder.toString());
        params.forEach(countQuery::setParameter);

        List<Object[]> list = selectQuery.getResultList();
        Long totalElements = (Long) countQuery.getSingleResult();
        PageRequest request = PageRequest.of(page, size);
        return new PageImpl<>(list, request, totalElements);
    }

}
