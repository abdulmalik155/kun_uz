package kunuz.uz.api.controller;

import kunuz.uz.api.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/v1/comment")
public class CommentController {

    @Autowired
    private CommentService service;

    //1. CREATE (ANY)
    //        (content,article_id,reply_id)
    //    2. UPDATE (ANY and owner)
    //         (content,article_id)
    //    3. DELETE (ADMIN,ANY(only owner))
    //    4. Get Article Comment List By Article Id
    //        id,created_date,update_date,profile(id,name,surname)
    //    5. Comment List (pagination) (ADMIN)
    //        (id,created_date,update_date,profile(id,name,surname),content,article(id,title),reply_id,)
    //    6. Comment Filter(id,created_date_from,created_date_to,profile_id,article_id) with Pagination (ADMIN)
    //        id,created_date,update_date,profile_id,content,article_id,reply_id,visible, like_count, dislike_count
    //    7. Get Replied Comment List by commentId
    //        id,created_date,update_date,profile(id,name,surname)
    //    8. Comment List by ArticleId. Berilgan Aticle-ga yozilgan comment-larni return qiladi.
    //          [
    //            {id,created_date,update_date,profile(id,name,image(id,url)),content,article_id, likeCount, DislikeCount}
    //          ]


}
