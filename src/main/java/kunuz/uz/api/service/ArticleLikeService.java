package kunuz.uz.api.service;

import jakarta.transaction.Transactional;
import kunuz.uz.api.enums.EmotionEnum;
import kunuz.uz.api.repository.interfaces.ArticleLikeRepository;
import kunuz.uz.api.util.SecurityUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@Slf4j
public class ArticleLikeService {

    @Autowired
    private ArticleLikeRepository repository;

    @Transactional(rollbackOn = {RuntimeException.class})
    public void likeTransaction(UUID articleId, EmotionEnum emotionEnum) {
        Long currentUserId = SecurityUtil.currentUserId();
        repository.likeTransaction(currentUserId, articleId, emotionEnum.name());
        log.debug("For article with id:{} came an emotion:{} from user with id:{}", articleId, emotionEnum.name(), currentUserId);
    }
}
