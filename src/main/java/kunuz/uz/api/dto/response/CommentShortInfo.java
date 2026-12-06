package kunuz.uz.api.dto.response;


import java.time.LocalDateTime;

public record CommentShortInfo(
        //(id,created_date,update_date,profile(id,name,surname),content,article(id,title),reply_id,)
        Integer id,
        LocalDateTime createdDate,
        LocalDateTime updatedDate,
        ProfileShortDTO profile,
        String content,
        ArticleShortDTO article,
        Integer replyId
) {
}
