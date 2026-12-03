package kunuz.uz.api.service;

import jakarta.transaction.Transactional;
import kunuz.uz.api.dto.request.CommentRequestDTO;
import kunuz.uz.api.dto.response.CommentResponseDTO;
import kunuz.uz.api.entity.CommentEntity;
import kunuz.uz.api.repository.interfaces.CommentRepository;
import kunuz.uz.api.util.SecurityUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class CommentService {

    @Autowired
    private CommentRepository repository;

    @Transactional(rollbackOn = {RuntimeException.class})
    public void create(CommentRequestDTO dto) {
        Long profileId = SecurityUtil.currentUserId();
        CommentEntity entity = new CommentEntity();
        entity.setContent(dto.content());
        entity.setArticleId(dto.articleId());
        entity.setProfileId(profileId);
        repository.save(entity);
    }

    public List<CommentResponseDTO> getCommentListByArticleId(UUID articleId) {
//        List<CommenShortMapper>
        return null;
    }
}
