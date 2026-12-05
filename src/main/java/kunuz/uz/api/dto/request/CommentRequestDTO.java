package kunuz.uz.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

public record CommentRequestDTO(
//         (content,article_id,reply_id)
        @NotBlank(message = "Content of comment is required")
        String content,

        @NotNull(message = "Article id is required")
        UUID articleId,

        @Positive(message = "Id can only be positive integer for comment's id")
        Integer replyId,

        @Positive(message = "Id can only be positive integer for comment's id")
        Integer commentId
) {
}
