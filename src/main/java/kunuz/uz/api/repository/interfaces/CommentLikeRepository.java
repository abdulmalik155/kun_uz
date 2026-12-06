package kunuz.uz.api.repository.interfaces;

import jakarta.transaction.Transactional;
import kunuz.uz.api.entity.CommentLikeEntity;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface CommentLikeRepository extends CrudRepository<CommentLikeEntity, Integer> {

    @Modifying
    @Transactional
    @Query(value = "call like_transaction_comment(:profileId, :commentId, :emotion)", nativeQuery = true)
    void likeTransaction(@Param("profileId") Long profileId,
                         @Param("commentId") Integer commentId,
                         @Param("emotion") String emotion);
}
