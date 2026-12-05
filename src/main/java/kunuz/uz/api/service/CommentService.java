package kunuz.uz.api.service;

import jakarta.validation.Valid;
import kunuz.uz.api.dto.request.CommentRequestDTO;
import kunuz.uz.api.dto.response.CommentResponseDTO;
import kunuz.uz.api.dto.response.CommentResponseShortDTO;
import kunuz.uz.api.dto.response.ProfileShortDTO;
import kunuz.uz.api.entity.CommentEntity;
import kunuz.uz.api.enums.ProfileRole;
import kunuz.uz.api.mapper.comment.CommentShortMapper;
import kunuz.uz.api.repository.interfaces.CommentRepository;
import kunuz.uz.api.util.SecurityUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class CommentService {

    @Autowired
    private CommentRepository repository;

    @Transactional(rollbackFor = {RuntimeException.class})
    public CommentResponseShortDTO create(CommentRequestDTO dto, Long profileId) {
        CommentEntity entity = new CommentEntity();
        entity.setContent(dto.content());
        entity.setArticleId(dto.articleId());
        entity.setProfileId(profileId);
        repository.save(entity);
        return toResponseDTO(entity);
    }

    public List<CommentResponseDTO> getCommentListByArticleId(UUID articleId) {
        List<CommentShortMapper> mappers = repository.findAllByArticleId(articleId);
        return toResponseDTOList(mappers);
    }

    private static List<CommentResponseDTO> toResponseDTOList(List<CommentShortMapper> mappers) {
        List<CommentResponseDTO> result = new LinkedList<>();
        for (CommentShortMapper mapper : mappers) {
            result.add(toResponseDTO(mapper));
        }
        return result;
    }

    private static CommentResponseDTO toResponseDTO(CommentShortMapper mapper) {
        return new CommentResponseDTO(
                mapper.getId(),
                mapper.getContent(),
                mapper.getCreatedDate(),
                mapper.getUpdatedDate(),
                new ProfileShortDTO(
                        mapper.getProfileId(),
                        mapper.getProfileName(),
                        mapper.getProfileSurname(),
                        mapper.getProfilePhotoId()
                )
        );
    }

    private static CommentResponseShortDTO toResponseDTO(CommentEntity entity) {
        return new CommentResponseShortDTO(
                entity.getId(),
                entity.getCreatedDate(),
                entity.getUpdatedDate(),
                entity.getProfileId()
        );
    }

    @Transactional(rollbackFor = {Exception.class})
    public void update(CommentRequestDTO dto, Long profileId) {
        int updated = repository.updateComment(dto.content(), dto.articleId(), profileId, dto.commentId(), LocalDateTime.now());
        if (updated == 0) {
            log.warn("Comment {} with profile {} was not updated", dto.commentId(), profileId);
        }
    }

    @Transactional(rollbackFor = {Exception.class})
    public void delete(Integer commentId, Long profileId) {
        int isDeleted = repository.deleteByIdAndProfileId(commentId, profileId, LocalDateTime.now(), ProfileRole.ROLE_ADMIN);
        if (isDeleted == 0) {
            log.warn("Comment was not deleted");
            throw new RuntimeException("Something went wrong. Couldn't delete the comment");
        }
    }
}
