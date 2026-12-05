package kunuz.uz.api.controller;

import jakarta.validation.Valid;
import kunuz.uz.api.dto.request.CommentRequestDTO;
import kunuz.uz.api.dto.response.CommentResponseDTO;
import kunuz.uz.api.dto.response.CommentResponseShortDTO;
import kunuz.uz.api.exceptions.UnauthorizedProfileException;
import kunuz.uz.api.service.CommentService;
import kunuz.uz.api.util.SecurityUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping(value = "/api/v1/comment")
public class CommentController {

    @Autowired
    private CommentService service;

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

    @PostMapping("/create")
    public ResponseEntity<CommentResponseShortDTO> create(@Valid @RequestBody CommentRequestDTO dto){
        Long profileId = SecurityUtil.currentUserId();
        if (profileId == null){
            log.warn("Profile id to create comment: {}", profileId);
            throw new UnauthorizedProfileException("Authorize to create comment");
        }
        return ResponseEntity.ok(service.create(dto, profileId));
    }

    @PutMapping("/update")
    public ResponseEntity<?> update(@Valid @RequestBody CommentRequestDTO dto){
        Long profileId = SecurityUtil.currentUserId();
        if (profileId == null){
            log.warn("Profile id to update comment: {}", profileId);
            throw new UnauthorizedProfileException("Authorize to update comment");
        }
        service.update(dto,profileId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/delete")
    public ResponseEntity<?> delete(@RequestParam("id") Integer commentId){
        Long profileId = SecurityUtil.currentUserId();
        if (profileId == null){
            log.warn("Profile id to delete comment: {}", profileId);
            throw new UnauthorizedProfileException("Authorize to delete comment");
        }
        service.delete(commentId, profileId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getCommentListByArticleId(@PathVariable("id")UUID articleId){
        List<CommentResponseDTO> resultList = service.getCommentListByArticleId(articleId);
        if(resultList.isEmpty()){
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(resultList);
    }



}
