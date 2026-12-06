package kunuz.uz.api.controller;

import kunuz.uz.api.enums.EmotionEnum;
import kunuz.uz.api.service.CommentLikeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/api/v1/comment-like")
public class CommentLikeController {

    @Autowired
    private CommentLikeService service;

    @PostMapping("/{id}")
    public ResponseEntity<?> likeTransaction(@PathVariable("id") Integer commentId,
                                             @RequestParam("emotion") EmotionEnum emotion){
        service.likeTransaction(commentId, emotion);
        return ResponseEntity.ok().build();
    }
}
