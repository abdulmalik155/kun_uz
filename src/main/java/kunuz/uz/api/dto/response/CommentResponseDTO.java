package kunuz.uz.api.dto.response;

import java.time.LocalDateTime;

public record CommentResponseDTO(
        Integer id,
        String content,
        LocalDateTime createdDate,
        LocalDateTime updatedDate,
        ProfileShortDTO profile
) {
}
