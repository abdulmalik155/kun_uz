package kunuz.uz.api.service;

import jakarta.transaction.Transactional;
import kunuz.uz.api.enums.EmotionEnum;
import kunuz.uz.api.repository.interfaces.ArticleLikeRepository;
import kunuz.uz.api.repository.interfaces.ArticleRepository;
import kunuz.uz.api.util.SecurityUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ArticleLikeService {

    @Autowired
    private ArticleRepository articleRepository;

    @Autowired
    private ArticleLikeRepository articleLikeRepository;

    @Autowired
    private RedisService redisService;

    @Transactional(rollbackOn = {RuntimeException.class})
    public void likeTransaction(UUID articleId, EmotionEnum emotionEnum) {
        Long currentUserId = SecurityUtil.currentUserId();
        articleLikeRepository.likeTransaction(currentUserId, articleId, emotionEnum.name());
        //create or replace procedure like_transaction
        //   (lt_profile_id     bigInt,
        //  lt_article_id     uuid,
        //  lt_emotion   varchar)
        //language plpgsql
        //as $$
        //declare
        //input_like_status varchar(10);
        //db_like_status varchar(10);
        //  begin
        //        input_like_status := lower(trim(lt_emotion));
        //
        //        if input_like_status not in('like','dislike') then
        //            raise exception 'No such action as %', input_like_status;
        //        end if;
        //
        //        if not exists(select 1 from profile where id = lt_profile_id) then
        //            raise exception 'No such user with id %', lt_profile_id;
        //        end if;
        //
        //        if not exists(select 1 from article where id = lt_article_id) then
        //            raise exception 'No such post with id %', lt_article_id;
        //        end if;
        //
        //
        //    select emotion into db_like_status
        //    from article_like
        //    where profile_id = lt_profile_id and article_id = lt_article_id;
        //
        //    if db_like_status is null then
        //         insert into article_like(profile_id, article_id, emotion, created_date)
        //         values (lt_profile_id, lt_article_id, input_like_status, NOW());
        //         if input_like_status = 'like' then
        //              update article set like_count = coalesce(like_count, 0) + 1
        //              where id = lt_article_id;
        //          elsif input_like_status = 'dislike' then
        //              update article set dislike_count = coalesce(dislike_count, 0) + 1
        //              where id = lt_article_id;
        //    elsif db_like_status = input_like_status then
        //          delete from article_like where profile_id = lt_profile_id and article_id = lt_article_id;
        //          if input_like_status = 'like' then
        //              update article set like_count = like_count - 1
        //              where article.id = lt_article_id;
        //          elsif input_like_status = 'dislike' then
        //              update article set dislike_count = dislike_count - 1
        //              where article.id = lt_article_id;
        //    else
        //        update article_like
        //        set emotion = input_like_status
        //        where profile_id = lt_profile_id and article_id = lt_article_id;
        //           if input_like_status = 'like' then
        //               update article
        //               set like_count = coalesce(like_count, 0) + 1, dislike_count = dislike_count - 1
        //               where id = lt_article_id;
        //           elsif input_like_status = 'dislike' then
        //              update article
        //              set dislike_count = coalesce(dislike_count, 0) + 1, like_count = like_count - 1
        //              where id = lt_article_id;
        //
        //        end if;
        //    end;
        //$$;
    }
}
