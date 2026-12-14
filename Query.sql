select * from profile where  id = 1;
select * from comment;
update profile set status = 'NOT_ACTIVE' where id = 526;
select * from comment;
select * from profile;

select * from flyway_schema_history;
delete from flyway_schema_history where description = 'seed core';
drop database kunuz;
create database kunuz;