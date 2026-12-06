
alter table comment
drop column like_count,
drop column dislike_count;
alter table comment
add column like_count bigInt default 0,
add column dislike_count bigInt default 0;
