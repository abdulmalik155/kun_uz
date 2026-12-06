package kunuz.uz.api.dto.response;

import java.util.UUID;

public record ArticleShortDTO(
        UUID id,
        String title
) {
}
