package kunuz.uz.api.mapper.article;


import kunuz.uz.api.enums.ArticleStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public interface ArticleShortMapper {
    //status,moderatorId, publisherId,publishedDate,
    UUID getId();

    String getTitle();

    ArticleStatus getStatus();

    Long getModeratorId();

    Long getPublisherId();

    String getDescription();

    String getImageId();

    String getImagePath();

    LocalDateTime getPublishedDate();

    Long getViewCount();
}
