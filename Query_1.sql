select * from article;
select * from category;
select * from article_category;
select * from article_section;
select * from article_tag;
select * from profile p
left join profile_role as pr on pr.profile_id = p.id;
select * from profile_role;
select * from section;
select * from region;
select * from article as a
where region_id=16 and a.status =  'PUBLISHED' and a.visible = 'TRUE';
select * from tag;
select * from article_category where category_id = 2;
select * from article_like;




create unique index idx_unique_active_like on article_like (article_id, profile_id) where visible = true;

create or replace procedure like_transaction
(lt_profile_id     bigInt,
 lt_article_id     uuid,
 lt_emotion   varchar)
language plpgsql
as $$
declare
input_like_status varchar(10);
db_like_status varchar(10);
begin

input_like_status := UPPER(trim(lt_emotion));

		if input_like_status is null or input_like_status not in('LIKE','DISLIKE') then
		    raise exception 'No such action as %', input_like_status
				using errcode = 'P0011';
		end if;
		if not exists(select 1 from profile where id = lt_profile_id) then
		    raise exception 'No such user with id %', lt_profile_id
			    using errcode = 'P0012';
		end if;

		perform 1 from article where id = lt_article_id for update;
		if not found then
		    raise exception 'No such post with id %', lt_article_id
				using errcode = 'P0012';
		end if;

		select emotion into db_like_status
		from article_like
		where profile_id = lt_profile_id and article_id = lt_article_id and visible = true;

    	if db_like_status is null then
			 insert into article_like(profile_id, article_id, emotion, created_date)
			 values (lt_profile_id, lt_article_id, input_like_status, NOW());
    	     if input_like_status = 'LIKE' then
    	          	update article set like_count = coalesce(like_count, 0) + 1
    	          	where id = lt_article_id;
    	     elsif input_like_status = 'DISLIKE' then
    	         	update article set dislike_count = coalesce(dislike_count, 0) + 1
    	         	where id = lt_article_id;
			 end if;
    	elsif db_like_status = input_like_status then
    	     update article_like set visible = false
			 where profile_id = lt_profile_id
			 		and article_id = lt_article_id
			 		and emotion = input_like_status
			 		and visible = true;
    	     if input_like_status = 'LIKE' then
    	         	update article set like_count = like_count - 1
    	         	where id = lt_article_id;
    	     elsif input_like_status = 'DISLIKE' then
    	         	update article set dislike_count = dislike_count - 1
    	         	where id = lt_article_id;
			 end if;
    	else
				update article_like set visible = false
			 where profile_id = lt_profile_id
			 		and article_id = lt_article_id
			 		and emotion = db_like_status
			 		and visible = true;
    	     insert into article_like(profile_id, article_id, emotion, created_date)
    	     values (lt_profile_id, lt_article_id, input_like_status, NOW());

    	     if input_like_status = 'LIKE' then
    	            update article
    	            set like_count = coalesce(like_count, 0) + 1, dislike_count = dislike_count - 1
    	            where id = lt_article_id;
    	     elsif input_like_status = 'DISLIKE' then
    	           update article
    	           set dislike_count = coalesce(dislike_count, 0) + 1, like_count = like_count - 1
    	           where id = lt_article_id;
			 end if;
		end if;
end;
$$;
		call like_transaction(182,'b64920fc-62da-48e5-badf-5e94408c6285', 'DISLIKE');

-- THIS procedure under this line uses delete statement to delete the emotion record
-- and update statement to change and update the emotion for specific article
--create or replace procedure like_transaction
--   (lt_profile_id     bigInt,
--  lt_article_id     uuid,
--  lt_emotion   varchar)
--language plpgsql
--as $$
--declare
--input_like_status varchar(10);
--db_like_status varchar(10);
--  begin
--        input_like_status := lower(trim(lt_emotion));
--
--        if input_like_status not in('like','dislike') then
--            raise exception 'No such action as %', input_like_status;
--        end if;
--
--        if not exists(select 1 from profile where id = lt_profile_id) then
--            raise exception 'No such user with id %', lt_profile_id;
--        end if;
--
--        if not exists(select 1 from article where id = lt_article_id) then
--            raise exception 'No such post with id %', lt_article_id;
--        end if;
--
--
--    select emotion into db_like_status
--    from article_like
--    where profile_id = lt_profile_id and article_id = lt_article_id;
--
--    if db_like_status is null then
--         insert into article_like(profile_id, article_id, emotion, created_date)
--         values (lt_profile_id, lt_article_id, input_like_status, NOW());
--         if input_like_status = 'like' then
--              update article set like_count = coalesce(like_count, 0) + 1
--              where id = lt_article_id;
--          elsif input_like_status = 'dislike' then
--              update article set dislike_count = coalesce(dislike_count, 0) + 1
--              where id = lt_article_id;
--    elsif db_like_status = input_like_status then
--          delete from article_like where profile_id = lt_profile_id and article_id = lt_article_id;
--          if input_like_status = 'like' then
--              update article set like_count = like_count - 1
--              where article.id = lt_article_id;
--          elsif input_like_status = 'dislike' then
--              update article set dislike_count = dislike_count - 1
--              where article.id = lt_article_id;
--    else
--        update article_like
--        set emotion = input_like_status
--        where profile_id = lt_profile_id and article_id = lt_article_id;
--           if input_like_status = 'like' then
--               update article
--               set like_count = coalesce(like_count, 0) + 1, dislike_count = dislike_count - 1
--               where id = lt_article_id;
--           elsif input_like_status = 'dislike' then
--              update article
--              set dislike_count = coalesce(dislike_count, 0) + 1, like_count = like_count - 1
--              where id = lt_article_id;
--
--        end if;
--    end;
--$$;