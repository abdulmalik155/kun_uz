package kunuz.uz.api.service;

import kunuz.uz.api.repository.interfaces.ArticleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ArticleLikeService {

    @Autowired
    private ArticleRepository articleRepository;

    public void likeTransaction(UUID articleId, String clientIp) {
//        int result = articleRepository.increaseLikeCount(articleId);
    }
}
