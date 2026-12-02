package kunuz.uz.api.controller;

import kunuz.uz.api.enums.EmotionEnum;
import kunuz.uz.api.service.ArticleLikeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/article-like")
public class ArticleLikeController {

    @Autowired
    private ArticleLikeService service;

    @PostMapping("/like/{id}")
    public ResponseEntity<?> likeTransaction(@PathVariable("id")UUID articleId,
                                             @RequestParam("emotion") EmotionEnum emotion){
        service.likeTransaction(articleId, emotion);
        return ResponseEntity.ok().build();
    }

}
