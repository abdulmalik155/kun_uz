package kunuz.uz.api.service;

import jakarta.transaction.Transactional;
import kunuz.uz.api.enums.EmotionEnum;
import kunuz.uz.api.repository.interfaces.ArticleLikeRepository;
import kunuz.uz.api.util.SecurityUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ArticleLikeService {

    @Autowired
    private ArticleLikeRepository articleLikeRepository;

    @Transactional(rollbackOn = {RuntimeException.class})
    public void likeTransaction(UUID articleId, EmotionEnum emotionEnum) {
        Long currentUserId = SecurityUtil.currentUserId();
        articleLikeRepository.likeTransaction(currentUserId, articleId, emotionEnum.name());



    }
}
