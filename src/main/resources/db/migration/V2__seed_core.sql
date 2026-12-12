----
---- PostgreSQL database dump
----
--
--
---- Dumped from database version 18.4
---- Dumped by pg_dump version 18.4
--
--SET statement_timeout = 0;
--SET lock_timeout = 0;
--SET idle_in_transaction_session_timeout = 0;
--SET transaction_timeout = 0;
--SET client_encoding = 'UTF8';
--SET standard_conforming_strings = on;
--SELECT pg_catalog.set_config('search_path', '', false);
--SET check_function_bodies = false;
--SET xmloption = content;
--SET client_min_messages = warning;
--SET row_security = off;
--
----
---- Data for Name: profile; Type: TABLE DATA; Schema: public; Owner: kun
----
--
--INSERT INTO public.profile (id, created_date, name, password, status, surname, visible, username, admin_id, photo_id, deleted_date, updated_date) VALUES (63, '2026-10-25 23:01:00.049255', 'alijon', '12345678', 'ACTIVE', NULL, true, NULL, NULL, NULL, NULL, NULL) ON CONFLICT DO NOTHING;
--INSERT INTO public.profile (id, created_date, name, password, status, surname, visible, username, admin_id, photo_id, deleted_date, updated_date) VALUES (82, '2026-10-25 23:02:34.813098', 'alijon', '12345678', 'ACTIVE', NULL, true, NULL, NULL, NULL, NULL, NULL) ON CONFLICT DO NOTHING;
--INSERT INTO public.profile (id, created_date, name, password, status, surname, visible, username, admin_id, photo_id, deleted_date, updated_date) VALUES (242, '2026-11-04 00:00:46.733397', 'Abdulmalik', '$2a$10$ndy80jL0lVlGl4pmnsrovO6cpNUGl/JwfxPAKxkCKLYRIrkiuj2Da', 'ACTIVE', 'Fayziyev', true, 'fymak2nd@gmail.com', NULL, NULL, NULL, NULL) ON CONFLICT DO NOTHING;
--INSERT INTO public.profile (id, created_date, name, password, status, surname, visible, username, admin_id, photo_id, deleted_date, updated_date) VALUES (92, '2026-10-25 23:04:31.189309', 'valijon', '12345678', 'ACTIVE', 'valibekov', true, NULL, NULL, NULL, NULL, NULL) ON CONFLICT DO NOTHING;
--INSERT INTO public.profile (id, created_date, name, password, status, surname, visible, username, admin_id, photo_id, deleted_date, updated_date) VALUES (302, '2026-11-04 11:37:16.549031', 'Ali', '$2a$10$fIU/cGwZTqn5V9lUYy/K5engVRWlrmozaxdSLhJe1TbGAuGu/aLR6', 'ACTIVE', 'Aliyev', false, 'abdulmalikschool21@gmail.com', NULL, NULL, NULL, NULL) ON CONFLICT DO NOTHING;
--INSERT INTO public.profile (id, created_date, name, password, status, surname, visible, username, admin_id, photo_id, deleted_date, updated_date) VALUES (502, '2026-11-04 19:05:02.15924', 'Ali', '$2a$10$CB9qr/TktBdgBnxeQ4XUf.gdcny77/KXt8LzsMO6eYQyKW5OU6g6K', 'ACTIVE', 'Aliyev', false, 'abdulmalikschool21@gmail.com', NULL, NULL, NULL, NULL) ON CONFLICT DO NOTHING;
--INSERT INTO public.profile (id, created_date, name, password, status, surname, visible, username, admin_id, photo_id, deleted_date, updated_date) VALUES (104, '2026-10-26 15:48:11.942706', 'g''anijon', '12345678', 'ACTIVE', 'g''anibekov', true, NULL, NULL, NULL, NULL, NULL) ON CONFLICT DO NOTHING;
--INSERT INTO public.profile (id, created_date, name, password, status, surname, visible, username, admin_id, photo_id, deleted_date, updated_date) VALUES (122, '2026-10-28 15:54:41.633549', 'Alishjon', '12345678', 'ACTIVE', 'Examplebekov', true, NULL, NULL, NULL, NULL, NULL) ON CONFLICT DO NOTHING;
--INSERT INTO public.profile (id, created_date, name, password, status, surname, visible, username, admin_id, photo_id, deleted_date, updated_date) VALUES (132, '2026-10-28 16:58:31.992347', 'Alishjonbek', '12345678', 'ACTIVE', 'Examplebekov', true, NULL, NULL, NULL, NULL, NULL) ON CONFLICT DO NOTHING;
--INSERT INTO public.profile (id, created_date, name, password, status, surname, visible, username, admin_id, photo_id, deleted_date, updated_date) VALUES (133, '2026-10-28 17:01:47.824204', 'Valish', '12345678', 'ACTIVE', 'Examplebekov', true, NULL, NULL, NULL, NULL, NULL) ON CONFLICT DO NOTHING;
--INSERT INTO public.profile (id, created_date, name, password, status, surname, visible, username, admin_id, photo_id, deleted_date, updated_date) VALUES (252, '2026-11-04 10:25:52.346562', 'Ali', '$2a$10$MGUfQmfER/Ns522lkZqcweXDpbnHBBT2pZhZe8qcAlhiNol1CUHh6', 'ACTIVE', 'Aliyev', true, 'abdulmalikfayziyev@gmail.com', NULL, NULL, NULL, NULL) ON CONFLICT DO NOTHING;
--INSERT INTO public.profile (id, created_date, name, password, status, surname, visible, username, admin_id, photo_id, deleted_date, updated_date) VALUES (262, '2026-11-04 11:14:37.843285', 'Ali', '$2a$10$2f6IFnzXAgVY00hC5M2yrepdcjjiXoY9T4UvdNhBImNckDNYnI3NC', 'NOT_ACTIVE', 'Aliyev', true, 'abdulmaliskfayziyev@gmail.com', NULL, NULL, NULL, NULL) ON CONFLICT DO NOTHING;
--INSERT INTO public.profile (id, created_date, name, password, status, surname, visible, username, admin_id, photo_id, deleted_date, updated_date) VALUES (62, '2026-10-25 22:58:57.947137', 'abdusattor', '12345678', 'ACTIVE', NULL, false, NULL, NULL, NULL, NULL, NULL) ON CONFLICT DO NOTHING;
--INSERT INTO public.profile (id, created_date, name, password, status, surname, visible, username, admin_id, photo_id, deleted_date, updated_date) VALUES (152, '2026-10-30 16:48:49.751522', 'Alibek', '$2a$10$tZPMjEkMmtPUvtq0lkYbh.h0K5ApyCzblXLea4V3O/4tz/H0X5c36', 'ACTIVE', 'Aliyev', false, '991234567', NULL, NULL, NULL, NULL) ON CONFLICT DO NOTHING;
--INSERT INTO public.profile (id, created_date, name, password, status, surname, visible, username, admin_id, photo_id, deleted_date, updated_date) VALUES (172, '2026-10-30 17:32:02.313759', 'Alibek', '$2a$10$lG7qDu//NQ9FhT6Xlxti/e4LQrmbrXM6GIJrrnqUQr.cItsKj1hPK', 'ACTIVE', 'Aliyev', true, '971234567', NULL, NULL, NULL, NULL) ON CONFLICT DO NOTHING;
--INSERT INTO public.profile (id, created_date, name, password, status, surname, visible, username, admin_id, photo_id, deleted_date, updated_date) VALUES (162, '2026-10-30 17:25:44.602571', 'Alishjon', '$2a$10$8Ba/Zdd9ZApcg9i3.ctHCutuvEgQ0ejn.e4odKeeZ6y88ulltVR1m', 'ACTIVE', 'Aliyev', true, '991234567', NULL, NULL, NULL, NULL) ON CONFLICT DO NOTHING;
--INSERT INTO public.profile (id, created_date, name, password, status, surname, visible, username, admin_id, photo_id, deleted_date, updated_date) VALUES (182, '2026-11-01 16:33:38.50681', 'Abdulloh', '$2a$10$5COx1b.ZIyKEAxHfipxLhedRPjIapEQObfCPOtxfaCMqViD.Q1FmG', 'ACTIVE', 'Aliyev', true, '951234567', NULL, NULL, NULL, NULL) ON CONFLICT DO NOTHING;
--INSERT INTO public.profile (id, created_date, name, password, status, surname, visible, username, admin_id, photo_id, deleted_date, updated_date) VALUES (534, '2026-11-05 12:05:53.364266', 'Ali', '$2a$10$hK3tVibwVAmhA96KLdfMnOndIdhSYWyGw5exGrck00FzExdVlqVaC', 'ACTIVE', 'Aliyev', true, 'abdulmalikschool21@gmail.com', NULL, NULL, NULL, NULL) ON CONFLICT DO NOTHING;
--INSERT INTO public.profile (id, created_date, name, password, status, surname, visible, username, admin_id, photo_id, deleted_date, updated_date) VALUES (663, '2026-11-06 17:02:06.274069', 'Ali', '$2a$10$TTti5Dh1mi6c./pQ8EhqbOVBAPv9MK4FRiNLQaO0FYjOMLtg21o4G', 'NOT_ACTIVE', 'Aliyev', true, '+998998707128', NULL, NULL, NULL, NULL) ON CONFLICT DO NOTHING;
--INSERT INTO public.profile (id, created_date, name, password, status, surname, visible, username, admin_id, photo_id, deleted_date, updated_date) VALUES (742, '2026-11-07 13:42:13.892712', 'Ali', '$2a$10$hQI24tcKgngyYEs2VYD5gOxRF1RTPtRjF5j3xwlaOwKIpsfPuvCSK', 'ACTIVE', 'Aliyev', true, '998998707128', NULL, NULL, NULL, NULL) ON CONFLICT DO NOTHING;
--INSERT INTO public.profile (id, created_date, name, password, status, surname, visible, username, admin_id, photo_id, deleted_date, updated_date) VALUES (752, '2026-11-26 14:58:25.17078', 'Admin', '$2a$10$41CiVOynp4gbq.2F4mFVLeTi.PXPktjUNL96Li8AaAco1FTqWNk96', 'ACTIVE', 'Adminov', true, 'adminbek', NULL, NULL, NULL, NULL) ON CONFLICT DO NOTHING;
--
--
----
---- Data for Name: profile_role; Type: TABLE DATA; Schema: public; Owner: kun
----
--
--INSERT INTO public.profile_role (id, profile_id, role) VALUES (1, 152, 'ROLE_MODERATOR') ON CONFLICT DO NOTHING;
--INSERT INTO public.profile_role (id, profile_id, role) VALUES (4, 162, 'ROLE_MODERATOR') ON CONFLICT DO NOTHING;
--INSERT INTO public.profile_role (id, profile_id, role) VALUES (5, 172, 'ROLE_MODERATOR') ON CONFLICT DO NOTHING;
--INSERT INTO public.profile_role (id, profile_id, role) VALUES (6, 162, 'ROLE_PUBLISHER') ON CONFLICT DO NOTHING;
--INSERT INTO public.profile_role (id, profile_id, role) VALUES (7, 172, 'ROLE_PUBLISHER') ON CONFLICT DO NOTHING;
--INSERT INTO public.profile_role (id, profile_id, role) VALUES (8, 182, 'ROLE_MODERATOR') ON CONFLICT DO NOTHING;
--INSERT INTO public.profile_role (id, profile_id, role) VALUES (69, 534, 'ROLE_USER') ON CONFLICT DO NOTHING;
--INSERT INTO public.profile_role (id, profile_id, role) VALUES (85, 663, 'ROLE_USER') ON CONFLICT DO NOTHING;
--INSERT INTO public.profile_role (id, profile_id, role) VALUES (29, 242, 'ROLE_USER') ON CONFLICT DO NOTHING;
--INSERT INTO public.profile_role (id, profile_id, role) VALUES (30, 252, 'ROLE_USER') ON CONFLICT DO NOTHING;
--INSERT INTO public.profile_role (id, profile_id, role) VALUES (31, 262, 'ROLE_USER') ON CONFLICT DO NOTHING;
--INSERT INTO public.profile_role (id, profile_id, role) VALUES (38, 302, 'ROLE_USER') ON CONFLICT DO NOTHING;
--INSERT INTO public.profile_role (id, profile_id, role) VALUES (99, 742, 'ROLE_USER') ON CONFLICT DO NOTHING;
--INSERT INTO public.profile_role (id, profile_id, role) VALUES (101, 752, 'ROLE_ADMIN') ON CONFLICT DO NOTHING;
--INSERT INTO public.profile_role (id, profile_id, role) VALUES (60, 502, 'ROLE_USER') ON CONFLICT DO NOTHING;
--
--
----
---- Data for Name: category; Type: TABLE DATA; Schema: public; Owner: kun
----
--
--INSERT INTO public.category (id, created_date, name_en, name_ru, name_uz, visible, order_number, key, creator_id, updated_date) VALUES (2, '2026-10-29 10:33:07.102514', 'Uzbekistan', 'Узбекистан', 'Özbekiston', false, 1, 'Uzbekiston', NULL, NULL) ON CONFLICT DO NOTHING;
--INSERT INTO public.category (id, created_date, name_en, name_ru, name_uz, visible, order_number, key, creator_id, updated_date) VALUES (3, '2026-10-29 16:20:49.95218', 'World', 'Мир', 'Jahon', true, 2, 'jahon', NULL, NULL) ON CONFLICT DO NOTHING;
--INSERT INTO public.category (id, created_date, name_en, name_ru, name_uz, visible, order_number, key, creator_id, updated_date) VALUES (4, '2026-10-29 16:23:59.150399', 'Economics', 'Экономика', 'Iqtisodiyot', true, 3, 'iqtisodiyot', NULL, NULL) ON CONFLICT DO NOTHING;
--INSERT INTO public.category (id, created_date, name_en, name_ru, name_uz, visible, order_number, key, creator_id, updated_date) VALUES (5, '2026-10-29 16:25:11.727997', 'Society', 'Общество', 'Jamiyat', false, 4, 'jamiyat', NULL, NULL) ON CONFLICT DO NOTHING;
--INSERT INTO public.category (id, created_date, name_en, name_ru, name_uz, visible, order_number, key, creator_id, updated_date) VALUES (6, '2026-12-04 16:15:17.322442', 'Loitering', 'Бездельничество', 'Bekorchilik', true, 5, 'bekorchili', NULL, NULL) ON CONFLICT DO NOTHING;
--
--
--
--
----
---- Data for Name: region; Type: TABLE DATA; Schema: public; Owner: kun
----
--
--INSERT INTO public.region (id, created_date, name_en, name_ru, name_uz, order_number, visible, key, admin_id, deleted_date, updated_date) VALUES (17, '2026-10-29 22:21:47.839378', 'Fake', 'Fake', 'Qlbaki', 13, false, 'fake', NULL, NULL, NULL) ON CONFLICT DO NOTHING;
--INSERT INTO public.region (id, created_date, name_en, name_ru, name_uz, order_number, visible, key, admin_id, deleted_date, updated_date) VALUES (2, '2026-10-27 11:05:43.342198', 'Tashkent Region', 'Ташкентская область', 'Toshkent viloyati', 1, true, 'toshkent-viloyati', NULL, NULL, NULL) ON CONFLICT DO NOTHING;
--INSERT INTO public.region (id, created_date, name_en, name_ru, name_uz, order_number, visible, key, admin_id, deleted_date, updated_date) VALUES (3, '2026-10-27 12:20:11.884512', 'Samarkand', 'Самарканд', 'Samarqand', 2, true, 'samarqand', NULL, NULL, NULL) ON CONFLICT DO NOTHING;
--INSERT INTO public.region (id, created_date, name_en, name_ru, name_uz, order_number, visible, key, admin_id, deleted_date, updated_date) VALUES (4, '2026-10-27 13:10:55.231043', 'Bukhara', 'Бухара', 'Buxoro', 3, true, 'buxoro', NULL, NULL, NULL) ON CONFLICT DO NOTHING;
--INSERT INTO public.region (id, created_date, name_en, name_ru, name_uz, order_number, visible, key, admin_id, deleted_date, updated_date) VALUES (5, '2026-10-27 14:02:18.665219', 'Andijan', 'Андижан', 'Andijon', 4, true, 'andijon', NULL, NULL, NULL) ON CONFLICT DO NOTHING;
--INSERT INTO public.region (id, created_date, name_en, name_ru, name_uz, order_number, visible, key, admin_id, deleted_date, updated_date) VALUES (6, '2026-10-27 14:55:39.401287', 'Fergana', 'Фергана', 'Farg''ona', 5, true, 'fargona', NULL, NULL, NULL) ON CONFLICT DO NOTHING;
--INSERT INTO public.region (id, created_date, name_en, name_ru, name_uz, order_number, visible, key, admin_id, deleted_date, updated_date) VALUES (7, '2026-10-27 15:30:14.992311', 'Namangan', 'Наманган', 'Namangan', 6, true, 'namangan', NULL, NULL, NULL) ON CONFLICT DO NOTHING;
--INSERT INTO public.region (id, created_date, name_en, name_ru, name_uz, order_number, visible, key, admin_id, deleted_date, updated_date) VALUES (8, '2026-10-27 16:12:05.145892', 'Kashkadarya', 'Кашкадарья', 'Qashqadaryo', 7, true, 'qashqadaryo', NULL, NULL, NULL) ON CONFLICT DO NOTHING;
--INSERT INTO public.region (id, created_date, name_en, name_ru, name_uz, order_number, visible, key, admin_id, deleted_date, updated_date) VALUES (9, '2026-10-27 17:05:51.732104', 'Surxandarya', 'Сурхандарья', 'Surxondaryo', 8, true, 'surxondaryo', NULL, NULL, NULL) ON CONFLICT DO NOTHING;
--INSERT INTO public.region (id, created_date, name_en, name_ru, name_uz, order_number, visible, key, admin_id, deleted_date, updated_date) VALUES (10, '2026-10-27 18:22:33.402198', 'Khorezm', 'Хорезм', 'Xorazm', 9, true, 'xorazm', NULL, NULL, NULL) ON CONFLICT DO NOTHING;
--INSERT INTO public.region (id, created_date, name_en, name_ru, name_uz, order_number, visible, key, admin_id, deleted_date, updated_date) VALUES (11, '2026-10-27 19:10:12.553912', 'Navoiy', 'Навои', 'Navoiy', 10, true, 'navoiy', NULL, NULL, NULL) ON CONFLICT DO NOTHING;
--INSERT INTO public.region (id, created_date, name_en, name_ru, name_uz, order_number, visible, key, admin_id, deleted_date, updated_date) VALUES (12, '2026-10-27 19:55:47.112049', 'Jizzakh', 'Джизак', 'Jizzax', 11, true, 'jizzax', NULL, NULL, NULL) ON CONFLICT DO NOTHING;
--INSERT INTO public.region (id, created_date, name_en, name_ru, name_uz, order_number, visible, key, admin_id, deleted_date, updated_date) VALUES (13, '2026-10-27 20:35:19.883411', 'Syrdarya', 'Сырдарья', 'Sirdaryo', 12, true, 'sirdaryo', NULL, NULL, NULL) ON CONFLICT DO NOTHING;
--INSERT INTO public.region (id, created_date, name_en, name_ru, name_uz, order_number, visible, key, admin_id, deleted_date, updated_date) VALUES (16, '2026-10-27 21:06:52.516879', 'Tashkent City', 'Ташкент', 'Toshkent shahri', 0, true, 'toshkent', NULL, NULL, NULL) ON CONFLICT DO NOTHING;
--
--
----
---- Data for Name: section; Type: TABLE DATA; Schema: public; Owner: kun
----
--
--INSERT INTO public.section (id, created_date, name_en, name_ru, name_uz, order_number, visible, key) VALUES (53, '2026-10-26 22:15:12.946873', 'Editor''s Choice', 'Выбор редакции', 'Muharrir tanlovi', 1, true, 'editors-choice') ON CONFLICT DO NOTHING;
--INSERT INTO public.section (id, created_date, name_en, name_ru, name_uz, order_number, visible, key) VALUES (52, '2026-10-26 22:13:39.278848', 'Main', 'Главное', 'Asosiy', 0, true, 'main') ON CONFLICT DO NOTHING;
--INSERT INTO public.section (id, created_date, name_en, name_ru, name_uz, order_number, visible, key) VALUES (54, '2026-10-26 22:16:37.064832', 'Actual', 'Актуальное', 'Dolzarb', 2, true, 'actual') ON CONFLICT DO NOTHING;
--INSERT INTO public.section (id, created_date, name_en, name_ru, name_uz, order_number, visible, key) VALUES (56, '2026-10-26 22:21:15.882507', 'Photo News', 'Фотоновости', 'Foto yangilik', 4, true, 'photo-news') ON CONFLICT DO NOTHING;
--INSERT INTO public.section (id, created_date, name_en, name_ru, name_uz, order_number, visible, key) VALUES (55, '2026-10-26 22:17:27.776334', 'Article', 'Статья', 'Maqola', 3, true, 'articles') ON CONFLICT DO NOTHING;
--INSERT INTO public.section (id, created_date, name_en, name_ru, name_uz, order_number, visible, key) VALUES (57, '2026-10-26 22:21:38.132075', 'Interview', 'Интервью', 'Intervyu', 5, true, 'interview') ON CONFLICT DO NOTHING;
--INSERT INTO public.section (id, created_date, name_en, name_ru, name_uz, order_number, visible, key) VALUES (58, '2026-10-26 22:22:00.738803', 'Business', 'Бизнес', 'Biznes', 6, true, 'business') ON CONFLICT DO NOTHING;
--INSERT INTO public.section (id, created_date, name_en, name_ru, name_uz, order_number, visible, key) VALUES (59, '2026-10-26 22:22:21.807403', 'Investigation', 'Расследование', 'Surishtiruv', 7, true, 'investigation') ON CONFLICT DO NOTHING;
--INSERT INTO public.section (id, created_date, name_en, name_ru, name_uz, order_number, visible, key) VALUES (60, '2026-10-26 22:22:42.059238', 'Video News', 'Видеоновости', 'Video yangilik', 8, true, 'video-news') ON CONFLICT DO NOTHING;
--INSERT INTO public.section (id, created_date, name_en, name_ru, name_uz, order_number, visible, key) VALUES (152, '2026-10-29 22:11:10.350025', 'Real stories', 'Жизненные истории', 'Hayotiy hikoyalar', 9, false, 'life-stories') ON CONFLICT DO NOTHING;
--
----
---- Name: category_id_seq; Type: SEQUENCE SET; Schema: public; Owner: kun
----
--
--SELECT pg_catalog.setval('public.category_id_seq', 6, true);
--
--
----
---- Name: profile_role_id_seq; Type: SEQUENCE SET; Schema: public; Owner: kun
----
--
--SELECT pg_catalog.setval('public.profile_role_id_seq', 101, true);
--
--
----
---- Name: region_id_seq; Type: SEQUENCE SET; Schema: public; Owner: kun
----
--
--SELECT pg_catalog.setval('public.region_id_seq', 17, true);
--
--SELECT pg_catalog.setval('public.profile_seq_db', COALESCE((SELECT MAX(id) FROM public.profile), 1) + 10, true);
--SELECT pg_catalog.setval('public.section_seq_db', COALESCE((SELECT MAX(id) FROM public.section), 1) + 50, true);
--
----
---- PostgreSQL database dump complete
----
--
--

-- ============================================================================
-- 1. PROFILES (20 total: 1 Admin, 3 Pub, 3 Mod, 3 Mod+Pub, 10 Users)
-- Password for all accounts: 12345
-- BCrypt hash ($2a$10$): $2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy
-- ============================================================================
INSERT INTO public.profile (id, created_date, name, surname, username, password, status, visible, admin_id, photo_id)
VALUES
    -- 1. Admin (id = 1, admin_id = NULL)
    (1, NOW(), 'Alisher', 'Karimov', '901234567', '$2a$10$VY0S4SLGvEItckVDbLNr0uNeAPZ0jlL8f.NVrJGWOa74RZ/tV7466', 'ACTIVE', true, NULL, NULL),

    -- 2. Publishers (ids 2..4)
    (2, NOW(), 'Bobur', 'Toshmatov', '911234567', '$2a$10$jUaVESFNmicldUE0MevCme.tB1EQ0wItRYHC.ExnTdhwEl8URcaqW', 'ACTIVE', true, 1, NULL),
    (3, NOW(), 'Sardor', 'Rahimov', '931234567', '$2a$10$rjpK3j3.T6WM7YEW4bkvLuIkB5GuBdwGgp626zcwXk17uWPvsjvoO', 'ACTIVE', true, 1, NULL),
    (4, NOW(), 'Dilshod', 'Nurmatov', '941234567', '$2a$10$3IzlaZcTzAOhEv60ADFcOehA.ebbrDEg/6d3WWKC7NDrLw9lyMgeO', 'ACTIVE', true, 1, NULL),

    -- 3. Moderators (ids 5..7)
    (5, NOW(), 'Malika', 'Sobirova', '951234567', '$2a$10$I4a7hly7X/Oz3tgQwue0EuGn6kD2aFE12cZbyCeND0LDf5fPh2oaO', 'ACTIVE', true, 1, NULL),
    (6, NOW(), 'Zarina', 'Yusupova', '971234567', '$2a$10$dQGK7QSGk3FwJ/VSgeoT6egf7NzRiU89gZwX06oRkeC9BVqDUnyfG', 'ACTIVE', true, 1, NULL),
    (7, NOW(), 'Nigora', 'Aliyeva', '981234567', '$2a$10$rVnc223ywJh7odcAjHXGvu87nD01lXoZ.Y3W216uiz.fWMuxBFDRe', 'ACTIVE', true, 1, NULL),

    -- 4. Both Moderator & Publisher (ids 8..10)
    (8, NOW(), 'Jasur', 'Qodirov', '991234567', '$2a$10$Gdox.RSPS20lywx91fTuZuwzJztSUDMvxQdAlsC0lOn25YFbvwt7O', 'ACTIVE', true, 1, NULL),
    (9, NOW(), 'Otabek', 'Mirzayev', '331234567', '$2a$10$NsVZ5QkMByGiGeFtbowIM.DOzd3gVH8LrBnX1s4.IoxTD7pzj0zUi', 'ACTIVE', true, 1, NULL),
    (10, NOW(), 'Sanjar', 'Xolmatov', '881234567', '$2a$10$vvLPfLU1K2kWwr1pmBgOTed8yjYfiDP9TgzXOlkWwjRKHt1bFyVQ6', 'ACTIVE', true, 1, NULL),

    -- 5. Normal Users (ids 11..20)
    (11, NOW(), 'Aziz', 'Abdullayev', '711234567', '$2a$10$kl6nrlNGw93VunVcaf08uu9gchry28YAJbdqrwhZqQ6cYZ6I3EnwK', 'ACTIVE', true, NULL, NULL),
    (12, NOW(), 'Bekzod', 'Ergashev', '771234567', '$2a$10$hn/HfUy59/m1oxP/fFaTZOkn7GekFiX8z/az.eYnpuZDYWquOrgYy', 'ACTIVE', true, NULL, NULL),
    (13, NOW(), 'Doston', 'Ismoilov', '501234567', '$2a$10$2gMxvpPkuY/V0/00SAd8P.eKy1odnQLqH.WXm2nIzwjCXt6E0Tm9u', 'ACTIVE', true, NULL, NULL),
    (14, NOW(), 'Eldor', 'Jo''rayev', '551234567', '$2a$10$vZlUrRNUTwBQJRK9.OqlzOkGVvH/paALsWH36SDFLIaNRRX.7F7BO', 'ACTIVE', true, NULL, NULL),
    (15, NOW(), 'Farrux', 'Kamilov', '201234567', '$2a$10$e1o7TawiL6PFteI.nFILeevcSgOWzaONUXSQ6jgMGu55rDHfjCxVW', 'ACTIVE', true, NULL, NULL),
    (16, NOW(), 'Gulnora', 'Latipova', '611234567', '$2a$10$QTWw/GSkP77e3At.ubd7j.tbSMR12kzlSg3qKCHIPkQs0fhoP8BvG', 'ACTIVE', true, NULL, NULL),
    (17, NOW(), 'Hulkar', 'Mahmudova', '621234567', '$2a$10$B0f6xjXs/h6EYWJjcAY8E.qhav592uDn6lo1KC/DA0YUl7n8Sxjxe', 'ACTIVE', true, NULL, NULL),
    (18, NOW(), 'Iroda', 'Nazarova', '651234567', '$2a$10$DbwfpnIimLjABWNR7YWq1egVPEHzePL.6c/E0WStMW03QU2EAp5Da', 'ACTIVE', true, NULL, NULL),
    (19, NOW(), 'Kamola', 'Oripova', '661234567', '$2a$10$OkVgMND0mJ8XEO6lRSt3MOMERe/p1ZQoKR7WfJKAx6oa3pjXx1er2', 'ACTIVE', true, NULL, NULL),
    (20, NOW(), 'Lola', 'Pulatova', '671234567', '$2a$10$OQZdnQfdTH7vIqZq/y51e.aN.ZA9hXG5jjCuSCY3RmGWZ2W1brVTy', 'ACTIVE', true, NULL, NULL)
ON CONFLICT DO NOTHING;

-- ============================================================================
-- 2. PROFILE ROLES
-- ============================================================================
INSERT INTO public.profile_role (id, profile_id, role)
VALUES
    -- Admin
    (1, 1, 'ROLE_ADMIN'),

    -- 3 Publishers
    (2, 2, 'ROLE_PUBLISHER'),
    (3, 3, 'ROLE_PUBLISHER'),
    (4, 4, 'ROLE_PUBLISHER'),

    -- 3 Moderators
    (5, 5, 'ROLE_MODERATOR'),
    (6, 6, 'ROLE_MODERATOR'),
    (7, 7, 'ROLE_MODERATOR'),

    -- 3 Both Moderator & Publisher
    (8, 8, 'ROLE_MODERATOR'),
    (9, 8, 'ROLE_PUBLISHER'),
    (10, 9, 'ROLE_MODERATOR'),
    (11, 9, 'ROLE_PUBLISHER'),
    (12, 10, 'ROLE_MODERATOR'),
    (13, 10, 'ROLE_PUBLISHER'),

    -- 10 Normal Users
    (14, 11, 'ROLE_USER'),
    (15, 12, 'ROLE_USER'),
    (16, 13, 'ROLE_USER'),
    (17, 14, 'ROLE_USER'),
    (18, 15, 'ROLE_USER'),
    (19, 16, 'ROLE_USER'),
    (20, 17, 'ROLE_USER'),
    (21, 18, 'ROLE_USER'),
    (22, 19, 'ROLE_USER'),
    (23, 20, 'ROLE_USER')
ON CONFLICT DO NOTHING;

-- ============================================================================
-- 3. REGIONS (14 Regions of Uzbekistan)
-- ============================================================================
INSERT INTO public.region (id, created_date, order_number, name_uz, name_ru, name_en, key, visible, admin_id)
VALUES
    (1, NOW(), 1, 'Toshkent shahri', 'Город Ташкент', 'Tashkent City', 'tashkent-city', true, 1),
    (2, NOW(), 2, 'Toshkent viloyati', 'Ташкентская область', 'Tashkent Region', 'tashkent-region', true, 1),
    (3, NOW(), 3, 'Andijon', 'Андижан', 'Andijan', 'andijan', true, 1),
    (4, NOW(), 4, 'Buxoro', 'Бухара', 'Bukhara', 'bukhara', true, 1),
    (5, NOW(), 5, 'Farg''ona', 'Фергана', 'Fergana', 'fergana', true, 1),
    (6, NOW(), 6, 'Jizzax', 'Джизак', 'Jizzakh', 'jizzakh', true, 1),
    (7, NOW(), 7, 'Xorazm', 'Хорезм', 'Khorezm', 'khorezm', true, 1),
    (8, NOW(), 8, 'Namangan', 'Наманган', 'Namangan', 'namangan', true, 1),
    (9, NOW(), 9, 'Navoiy', 'Навои', 'Navoiy', 'navoiy', true, 1),
    (10, NOW(), 10, 'Qashqadaryo', 'Кашкадарья', 'Kashkadarya', 'kashkadarya', true, 1),
    (11, NOW(), 11, 'Qoraqalpog''iston', 'Каракалпакстан', 'Karakalpakstan', 'karakalpakstan', true, 1),
    (12, NOW(), 12, 'Samarqand', 'Самарканд', 'Samarkand', 'samarkand', true, 1),
    (13, NOW(), 13, 'Sirdaryo', 'Сырдарья', 'Syrdarya', 'syrdarya', true, 1),
    (14, NOW(), 14, 'Surxondaryo', 'Сурхандарья', 'Surkhandarya', 'surkhandarya', true, 1)
ON CONFLICT DO NOTHING;

-- ============================================================================
-- 4. CATEGORIES (7 Core Categories)
-- ============================================================================
INSERT INTO public.category (id, created_date, order_number, name_uz, name_ru, name_en, key, visible, creator_id)
VALUES
    (1, NOW(), 1, 'O''zbekiston', 'Узбекистан', 'Uzbekistan', 'uzbekistan', true, 1),
    (2, NOW(), 2, 'Jahon', 'Мир', 'World', 'world', true, 1),
    (3, NOW(), 3, 'Iqtisodiyot', 'Экономика', 'Economy', 'economy', true, 1),
    (4, NOW(), 4, 'Sport', 'Спорт', 'Sport', 'sport', true, 1),
    (5, NOW(), 5, 'Audio', 'Аудио', 'Audio', 'audio', true, 1),
    (6, NOW(), 6, 'Video', 'Видео', 'Video', 'video', true, 1),
    (7, NOW(), 7, 'Jamiyat', 'Общество', 'Society', 'society', true, 1)
ON CONFLICT DO NOTHING;

-- ============================================================================
-- 5. SECTIONS (10 Core Sections)
-- ============================================================================
INSERT INTO public.section (id, created_date, order_number, name_uz, name_ru, name_en, key, visible, admin_id)
VALUES
    (1, NOW(), 1, 'Asosiy', 'Главное', 'Main', 'main', true, 1),
    (2, NOW(), 2, 'Muharrir tanlovi', 'Выбор редакции', 'Editors Choice', 'editors-choice', true, 1),
    (3, NOW(), 3, 'Dolzarb', 'Актуальное', 'Trending', 'trending', true, 1),
    (4, NOW(), 4, 'Maqola', 'Статьи', 'Articles', 'articles', true, 1),
    (5, NOW(), 5, 'Foto yangilik', 'Фотоновости', 'Photo News', 'photo-news', true, 1),
    (6, NOW(), 6, 'Interview', 'Интервью', 'Interview', 'interview', true, 1),
    (7, NOW(), 7, 'Biznes', 'Бизнес', 'Business', 'business', true, 1),
    (8, NOW(), 8, 'Surishtiruv', 'Расследования', 'Investigation', 'investigation', true, 1),
    (9, NOW(), 9, 'Video yangilik', 'Видеоновости', 'Video News', 'video-news', true, 1),
    (10, NOW(), 10, 'E''lonlar', 'Объявления', 'Announcements', 'announcements', true, 1)
ON CONFLICT DO NOTHING;

-- ============================================================================
-- 6. SEQUENCE RESETS
-- ============================================================================
SELECT pg_catalog.setval('public.profile_seq_db', COALESCE((SELECT MAX(id) FROM public.profile), 1) + 10, true);
SELECT pg_catalog.setval('public.section_seq_db', COALESCE((SELECT MAX(id) FROM public.section), 1) + 50, true);
SELECT pg_catalog.setval('public.profile_role_id_seq', COALESCE((SELECT MAX(id) FROM public.profile_role), 1), true);
SELECT pg_catalog.setval('public.region_id_seq', COALESCE((SELECT MAX(id) FROM public.region), 1), true);
SELECT pg_catalog.setval('public.category_id_seq', COALESCE((SELECT MAX(id) FROM public.category), 1), true);

