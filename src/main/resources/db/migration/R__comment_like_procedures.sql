--
-- Name: like_transaction_comment(bigint, integer, character varying); Type: PROCEDURE; Schema: public; Owner: -
--

CREATE OR REPLACE PROCEDURE public.like_transaction_comment(IN lt_profile_id bigint, IN lt_comment_id integer, IN lt_emotion character varying)
    LANGUAGE plpgsql
    AS $$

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



		perform 1 from comment where id = lt_comment_id for update;

		if not found then

		    raise exception 'No such comment with id %', lt_comment_id

				using errcode = 'P0012';

		end if;



		select emotion into db_like_status

		from comment_like

		where profile_id = lt_profile_id and comment_id = lt_comment_id and visible = true;



    	if db_like_status is null then

			 insert into comment_like(profile_id, comment_id, emotion, created_date)

			 values (lt_profile_id, lt_comment_id, input_like_status, NOW());

    	     if input_like_status = 'LIKE' then

    	          	update comment set like_count = coalesce(like_count, 0) + 1

    	          	where id = lt_comment_id;

    	     elsif input_like_status = 'DISLIKE' then

    	         	update comment set dislike_count = coalesce(dislike_count, 0) + 1

    	         	where id = lt_comment_id;

			 end if;

    	elsif db_like_status = input_like_status then

    	     update comment_like set visible = false

			 where profile_id = lt_profile_id

			 		and comment_id = lt_comment_id

			 		and emotion = input_like_status

			 		and visible = true;

    	     if input_like_status = 'LIKE' then

    	         	update comment set like_count = like_count - 1

    	         	where id = lt_comment_id;

    	     elsif input_like_status = 'DISLIKE' then

    	         	update comment set dislike_count = dislike_count - 1

    	         	where id = lt_comment_id;

			 end if;

    	else

				update comment_like set visible = false

			 where profile_id = lt_profile_id

			 		and comment_id = lt_comment_id

			 		and emotion = db_like_status

			 		and visible = true;

    	     insert into comment_like(profile_id, comment_id, emotion, created_date)

    	     values (lt_profile_id, lt_comment_id, input_like_status, NOW());



    	     if input_like_status = 'LIKE' then

    	            update comment

    	            set like_count = coalesce(like_count, 0) + 1, dislike_count = dislike_count - 1

    	            where id = lt_comment_id;

    	     elsif input_like_status = 'DISLIKE' then

    	           update comment

    	           set dislike_count = coalesce(dislike_count, 0) + 1, like_count = like_count - 1

    	           where id = lt_comment_id;

			 end if;

		end if;

end;

$$;