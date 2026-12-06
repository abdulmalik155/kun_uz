package kunuz.uz.api.mapper.comment;


import java.time.LocalDateTime;
import java.util.UUID;

public interface CommentShortMapper {
    Integer getId();

    String getContent();

    LocalDateTime getCreatedDate();

    LocalDateTime getUpdatedDate();

    Long getProfileId();

    String getProfileName();

    String getProfileSurname();

    String getProfilePhotoId();

    UUID getArticleId();

    String getArticleTitle();

    Integer getReplyId();

    Boolean getVisible();

    Long getLikeCount();

    Long getDislikeCount();
}
