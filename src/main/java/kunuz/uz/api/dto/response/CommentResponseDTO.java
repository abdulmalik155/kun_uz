package kunuz.uz.api.dto.response;

import java.time.LocalDateTime;

public record CommentResponseDTO(
        Integer id,
        LocalDateTime createdDate,
        LocalDateTime updatedDate,
        ProfileShortDTO profile
) {
}
