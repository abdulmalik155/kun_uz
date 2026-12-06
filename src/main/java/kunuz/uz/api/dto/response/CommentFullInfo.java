package kunuz.uz.api.dto.response;

import java.time.LocalDateTime;

public record CommentFullInfo(
        Integer id,
        LocalDateTime createdDate,
        LocalDateTime updatedDate,
        ProfileShortInfo profile,
        String content,
        ArticleShortDTO article,
        Integer replyId,
        Boolean visible,
        Long likeCount,
        Long dislikeCount
) {
}
