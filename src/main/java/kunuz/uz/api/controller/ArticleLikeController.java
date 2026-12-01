package kunuz.uz.api.controller;

import jakarta.servlet.http.HttpServletRequest;
import kunuz.uz.api.service.ArticleLikeService;
import kunuz.uz.api.util.HttpRequestUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
//
//    @PostMapping("/like/{id}")
//    public ResponseEntity<?> likeTransaction(@PathVariable("id")UUID articleId, HttpServletRequest request){
//        String clientIp = HttpRequestUtil.getClientIp(request);
//        service.likeTransaction(articleId, clientIp);
//    }

}
