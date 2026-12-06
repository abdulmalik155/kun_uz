package kunuz.uz.api.controller;

import jakarta.validation.Valid;
import kunuz.uz.api.dto.request.CommentFilterDTO;
import kunuz.uz.api.dto.request.CommentRequestDTO;
import kunuz.uz.api.dto.response.*;
import kunuz.uz.api.service.CommentService;
import kunuz.uz.api.util.SecurityUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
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

    @PostMapping("/create")
    public ResponseEntity<CommentResponseShortDTO> create(@Valid @RequestBody CommentRequestDTO dto){
        Long profileId = SecurityUtil.currentUserId();
        return ResponseEntity.ok(service.create(dto, profileId));
    }

    @PutMapping("/update")
    public ResponseEntity<?> update(@Valid @RequestBody CommentRequestDTO dto){
        Long profileId = SecurityUtil.currentUserId();
        service.update(dto,profileId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/delete")
    public ResponseEntity<?> delete(@RequestParam("id") Integer commentId){
        Long profileId = SecurityUtil.currentUserId();
        service.delete(commentId, profileId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<List<CommentResponseDTO>> getCommentListByArticleId(@PathVariable("id")UUID articleId){
        List<CommentResponseDTO> resultList = service.getCommentListByArticleId(articleId);
        if(resultList.isEmpty()){
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(resultList);
    }

    @GetMapping("/paging/{id}")
    public ResponseEntity<Page<CommentShortInfo>> paging(@PathVariable("id") UUID articleId,
                                                                 @RequestParam(value = "page", defaultValue = "1") int page,
                                                                 @RequestParam(value = "size", defaultValue = "10") int size){
        Long profileId = SecurityUtil.currentUserId();
        Page<CommentShortInfo> result = service.paging(page,size,articleId, profileId);
        if(result.isEmpty()){
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(result);
    }

    @PostMapping("/filter")
    public ResponseEntity<Page<CommentFullInfo>> filter(@RequestBody CommentFilterDTO dto,
                                                        @RequestParam(value = "page", defaultValue = "1") int page,
                                                        @RequestParam(value = "size", defaultValue = "10") int size){
        Page<CommentFullInfo> resultPage = service.filter(page,size,dto);
        if(resultPage.isEmpty()){
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(resultPage);
    }

    @GetMapping("/reply-list/{id}")
    public ResponseEntity<List<CommentResponseDTO>> getReplyList(@PathVariable("id") Integer commentId){
        List<CommentResponseDTO> resultList= service.getReplyList(commentId);
        if(resultList.isEmpty()){
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(resultList);
    }

    @GetMapping("/full-info-comment-list/{id}")
    public ResponseEntity<List<CommentFullInfo>> getCommentListByArticleIdFull(@PathVariable("id") UUID articleId){
        List<CommentFullInfo> resultList= service.getCommentListByArticleIdFull(articleId);
        if(resultList.isEmpty()){
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(resultList);
    }
}
