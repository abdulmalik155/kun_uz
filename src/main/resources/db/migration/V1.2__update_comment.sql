alter table comment drop column reply_id;
alter table comment
add column if not exists reply_id int2 references comment(id);