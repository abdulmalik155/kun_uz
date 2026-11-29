package kunuz.uz.api.mapper.article;

import kunuz.uz.api.mapper.region.RegionShort;

import java.time.LocalDateTime;
import java.util.UUID;

public interface ArticleFullMapper {
    UUID getId();

    String getTitle();

    String getDescription();

    String getContent();

    Long getSharedCount();

//    RegionShort getRegion();

    LocalDateTime getPublishedDate();

    Long getViewCount();

    Long getLikeCount();

}
