package kunuz.uz.api.mapper.article;

import java.time.LocalDateTime;
import java.util.UUID;

public interface ArticleFullMapper {
    UUID getId();

    String getTitle();

    String getDescription();

    String getContent();

    String getImageId();

    String getImagePath();

    Long getSharedCount();

    Integer getRegionId();

    String getRegionKey();

    String getRegionName();

    LocalDateTime getPublishedDate();

    String getCategoryJson();

    String getSectionJson();

    Long getViewCount();

    Long getLikeCount();

    Long getModeratorId();

    String getModeratorName();

    String getModeratorSurname();

    String getModeratorPhotoId();

    String getTagJson();
//id(uuid),title,description,content,shared_count,
//        region(key,name),categoryList[{key,name},{}], sectionList[{id,name},{id,name}] published_date,view_count,like_count,
//        tagList[name,name]
}
