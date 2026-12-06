package kunuz.uz.api.dto.request;

import java.time.LocalDate;
import java.util.UUID;

public record CommentFilterDTO(
        //id,created_date_from,created_date_to,profile_id,article_id
        Integer id,
        LocalDate createdDateFrom,
        LocalDate createdDateTo,
        Long profileId,
        UUID articleId
) {
}
