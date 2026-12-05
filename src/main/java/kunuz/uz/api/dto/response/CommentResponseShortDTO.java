package kunuz.uz.api.dto.response;

import java.time.LocalDateTime;

public record CommentResponseShortDTO(
        Integer id,
        LocalDateTime createdDate,
        LocalDateTime updatedDate,
        Long profileId
) {

}
