package kunuz.uz.api.service;

import kunuz.uz.api.dto.request.CommentFilterDTO;
import kunuz.uz.api.dto.request.CommentRequestDTO;
import kunuz.uz.api.dto.response.*;
import kunuz.uz.api.entity.CommentEntity;
import kunuz.uz.api.enums.Language;
import kunuz.uz.api.enums.ProfileRole;
import kunuz.uz.api.exceptions.AccessForbiddenException;
import kunuz.uz.api.exceptions.AppBadException;
import kunuz.uz.api.exceptions.CommentNotFoundException;
import kunuz.uz.api.mapper.comment.CommentShortMapper;
import kunuz.uz.api.repository.custom.classes.CommentCustomRepository;
import kunuz.uz.api.repository.interfaces.CommentRepository;
import kunuz.uz.api.util.LanguageUtil;
import kunuz.uz.api.util.PaginationUtil;
import kunuz.uz.api.util.SecurityUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
public class CommentService {

    @Autowired
    private CommentRepository repository;

    @Autowired
    private CommentCustomRepository customRepository;

    @Autowired
    private AttachService attachService;

    @Autowired
    private MessageSource messageSource;

    @Transactional(rollbackFor = {RuntimeException.class})
    public CommentResponseShortDTO create(CommentRequestDTO dto) {
        Long profileId = SecurityUtil.currentUserId();
        CommentEntity entity = new CommentEntity();
        entity.setContent(dto.content());
        entity.setArticleId(dto.articleId());
        entity.setProfileId(profileId);
        if (dto.replyId() != null) {
            entity.setReplyId(dto.replyId());
        }
        repository.save(entity);
        log.info("Comment with id:{} is created by profile with id:{}", entity.getId(), profileId);
        return toResponseDTO(entity);
    }

    private static CommentResponseShortDTO toResponseDTO(CommentEntity entity) {
        return new CommentResponseShortDTO(
                entity.getId(),
                entity.getCreatedDate(),
                entity.getUpdatedDate(),
                entity.getProfileId()
        );
    }

    public List<CommentResponseDTO> getCommentListByArticleId(UUID articleId) {
        List<CommentShortMapper> mappers = repository.findAllByArticleId(articleId);
        return toResponseDTOList(mappers);
    }

    @Transactional(rollbackFor = {Exception.class})
    public void update(CommentRequestDTO dto) {
        Long profileId = SecurityUtil.currentUserId();
        CommentEntity entity = getOrThrow(dto.commentId());
        if (!entity.getProfileId().equals(profileId)) {
            log.warn("Profile with id:{} is not the creator of comment with id:{}", profileId, dto.commentId());
            throw new AccessForbiddenException(
                    messageSource
                            .getMessage("comment.forbidden.profile", null, Locale.of(LanguageUtil.currentLang().name().toLowerCase()))
            );
        }
        int updated = repository.updateComment(dto.content(), dto.articleId(), profileId, dto.commentId(), LocalDateTime.now());
        if (updated == 0) {
            log.warn("Comment with id:{} with profile id:{} was not updated", dto.commentId(), profileId);
            throw new AppBadException(
                    messageSource
                            .getMessage("comment.update.failed", null, Locale.of(LanguageUtil.currentLang().name().toLowerCase()))
            );
        }
        log.info("Comment with id:{} with profile id:{} was updated", dto.commentId(), profileId);
    }

    @Transactional(rollbackFor = {Exception.class})
    public void delete(Integer commentId) {
        Long profileId = SecurityUtil.currentUserId();
        CommentEntity entity = getOrThrow(commentId);
        if (!entity.getProfileId().equals(profileId)) {
            log.warn("Profile with id:{} is not the creator of Comment with id:{}", profileId, commentId);
            throw new AccessForbiddenException(
                    messageSource
                            .getMessage("comment.forbidden.profile", null, Locale.of(LanguageUtil.currentLang().name().toLowerCase())));
        }
        int isDeleted = repository.deleteByIdAndProfileId(commentId, profileId, LocalDateTime.now(), ProfileRole.ROLE_ADMIN);
        if (isDeleted == 0) {
            log.warn("Comment with id:{} with profile id: {} was not deleted", commentId, profileId);
            throw new AppBadException(
                    messageSource
                            .getMessage("comment.delete.failed", null, Locale.of(LanguageUtil.currentLang().name().toLowerCase()))
            );
        }
        log.info("Comment with id:{} with profile id: {} was soft deleted(visible=false)", commentId, profileId);
    }

    private CommentEntity getOrThrow(Integer id) {
        Optional<CommentEntity> optional = repository.findByIdAndVisibleTrue(id);
        if (optional.isEmpty()) {
            log.warn("Comment with id:{} not found", id);
            throw new CommentNotFoundException(
                    messageSource
                            .getMessage("comment.not.found", null, Locale.of(LanguageUtil.currentLang().name().toLowerCase()))
            );
        }
        return optional.get();
    }


    public Page<CommentShortInfo> paging(int page, int size, UUID articleId) {
        page = PaginationUtil.check(page, size);
        Language language = LanguageUtil.currentLang();
        PageRequest request = PageRequest.of(page, size, Sort.by("createdDate").descending());
        Page<CommentShortMapper> resultPage = repository.findAllByArticleId(articleId, request, language);
        return new PageImpl<>(toShortList(resultPage.getContent()), resultPage.getPageable(), resultPage.getTotalElements());
    }

    public Page<CommentFullInfo> filter(int page, int size, CommentFilterDTO dto) {
        page = PaginationUtil.check(page, size);
        Page<Object[]> result = customRepository.filter(page, size, dto);
        return new PageImpl<>(toFullInfoList(result.getContent()), result.getPageable(), result.getTotalElements());
    }

    public List<CommentResponseDTO> getReplyList(Integer commentId) {
        List<CommentShortMapper> result = repository.findAllByCommentId(commentId);
        return toResponseDTOList(result);
    }

    public List<CommentFullInfo> getCommentListByArticleIdFull(UUID articleId) {
        List<CommentShortMapper> result = repository.findAllByArticleIdFull(articleId);
        return toInfoList(result);
    }

    private List<CommentFullInfo> toInfoList(List<CommentShortMapper> result) {
        List<CommentFullInfo> list = new LinkedList<>();
        for (CommentShortMapper commentShortMapper : result) {
            CommentFullInfo info = toInfo(commentShortMapper);
            list.add(info);
        }
        return list;
    }

    private CommentFullInfo toInfo(CommentShortMapper mapper) {
        return new CommentFullInfo(
                mapper.getId(),
                mapper.getCreatedDate(),
                mapper.getUpdatedDate(),
                new ProfileShortInfo(
                        mapper.getProfileId(),
                        mapper.getProfileName(),
                        mapper.getProfileSurname(),
                        new AttachResponseDTO(
                                mapper.getProfilePhotoId(),
                                attachService.openUrl(mapper.getProfilePhotoId())
                        )
                ),
                mapper.getContent(),
                new ArticleShortDTO(
                        mapper.getArticleId(),
                        mapper.getArticleTitle()
                ),
                mapper.getReplyId(),
                mapper.getVisible(),
                mapper.getLikeCount(),
                mapper.getDislikeCount()
        );
    }

    private List<CommentFullInfo> toFullInfoList(List<Object[]> content) {
        List<CommentFullInfo> list = new LinkedList<>();
        for (Object[] object : content) {
            CommentFullInfo info = toFullInfo(object);
            list.add(info);
        }
        return list;
    }

    private CommentFullInfo toFullInfo(Object[] object) {
        return new CommentFullInfo(
                (Integer) object[0],
                (LocalDateTime) object[1],
                (LocalDateTime) object[2],
                new ProfileShortInfo(
                        (Long) object[3],
                        (String) object[4],
                        (String) object[5],
                        new AttachResponseDTO(
                                (String) object[6],
                                attachService.openUrl((String) object[6])
                        )
                ),
                (String) object[7],
                new ArticleShortDTO(
                        (UUID) object[8],
                        (String) object[9]
                ),
                (Integer) object[10],
                (Boolean) object[11],
                (Long) object[12],
                (Long) object[13]
        );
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


    private static List<CommentShortInfo> toShortList(List<CommentShortMapper> mappers) {
        List<CommentShortInfo> result = new LinkedList<>();
        for (CommentShortMapper mapper : mappers) {
            result.add(toShortInfo(mapper));
        }
        return result;
    }

    private static CommentShortInfo toShortInfo(CommentShortMapper mapper) {
        return new CommentShortInfo(
                mapper.getId(),
                mapper.getCreatedDate(),
                mapper.getUpdatedDate(),
                new ProfileShortDTO(
                        mapper.getProfileId(),
                        mapper.getProfileName(),
                        mapper.getProfileSurname(),
                        mapper.getProfilePhotoId()),
                mapper.getContent(),
                new ArticleShortDTO(
                        mapper.getArticleId(),
                        mapper.getArticleTitle()),
                mapper.getReplyId()
        );
    }

}