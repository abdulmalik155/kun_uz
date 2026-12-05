package kunuz.uz.api.mapper.comment;


import java.time.LocalDateTime;

public interface CommentShortMapper {
    Integer getId();

    String getContent();

    LocalDateTime getCreatedDate();

    LocalDateTime getUpdatedDate();

    Long getProfileId();

    String getProfileName();

    String getProfileSurname();

    String getProfilePhotoId();
}
