package kunuz.uz.api.service;

import jakarta.transaction.Transactional;
import kunuz.uz.api.enums.EmotionEnum;
import kunuz.uz.api.repository.interfaces.CommentLikeRepository;
import kunuz.uz.api.util.SecurityUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CommentLikeService {

    @Autowired
    private CommentLikeRepository repository;

    @Transactional(rollbackOn = {RuntimeException.class})
    public void likeTransaction(Integer commentId, EmotionEnum emotionEnum) {
        Long currentUserId = SecurityUtil.currentUserId();
        repository.likeTransaction(currentUserId, commentId, emotionEnum.name());
    }
}
