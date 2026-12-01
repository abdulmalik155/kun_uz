package kunuz.uz.api.controller;

import jakarta.servlet.http.HttpServletRequest;
import kunuz.uz.api.enums.EmotionEnum;
import kunuz.uz.api.service.ArticleLikeService;
import kunuz.uz.api.util.HttpRequestUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/article-like")
public class ArticleLikeController {

    @Autowired
    private ArticleLikeService service;
    //7. ArticleLike
    //    1. Like (ANY)
    //        (article_id)
    //    2. Dislike (ANY
    //        (article_id)
    //    3. Remove (ANY
    //        (article_id)

    @PostMapping("/like/{id}")
    public ResponseEntity<?> likeTransaction(@PathVariable("id")UUID articleId,
                                             @RequestParam("emotion") EmotionEnum emotion){
        service.likeTransaction(articleId, emotion);
        return ResponseEntity.ok().build();
    }

}
