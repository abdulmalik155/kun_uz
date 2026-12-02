package kunuz.uz.api.repository.interfaces;

import kunuz.uz.api.entity.CommentEntity;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CommentRepository extends CrudRepository<CommentEntity,Integer> {
}
