alter table comment
add column if not exists reply_id int2 references comment(id);