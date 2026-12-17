-- Demo content for a local database. Safe to run more than once.
-- Demo accounts use the password: ImpulseDemo2026!
BEGIN;

INSERT INTO users (first_name, last_name, phone, email, password_hash, avatar_url, description)
VALUES
    ('Алексей', 'Морозов', '+375291000001', 'alex.demo@impulse.local', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGunyaK7.1Z8Vq3wK', '/media/avatars/alex.jpg', 'Люблю бег и городские события.'),
    ('Мария', 'Соколова', '+375291000002', 'maria.demo@impulse.local', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGunyaK7.1Z8Vq3wK', '/media/avatars/maria.jpg', 'Фотографирую и открываю новые места.'),
    ('Иван', 'Ковалёв', '+375291000003', 'ivan.demo@impulse.local', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGunyaK7.1Z8Vq3wK', '/media/avatars/ivan.jpg', 'Организую встречи и тренировки.')
ON CONFLICT (phone) DO UPDATE SET
    first_name = EXCLUDED.first_name,
    last_name = EXCLUDED.last_name,
    email = EXCLUDED.email,
    password_hash = EXCLUDED.password_hash,
    avatar_url = EXCLUDED.avatar_url,
    description = EXCLUDED.description;

INSERT INTO user_follows (follower_id, followed_id)
SELECT follower.id, followed.id
FROM users follower
CROSS JOIN users followed
WHERE (follower.phone, followed.phone) IN (
    ('+375291000001', '+375291000002'),
    ('+375291000002', '+375291000001'),
    ('+375291000003', '+375291000001')
)
ON CONFLICT DO NOTHING;

DELETE FROM news WHERE title IN (
    'Первый городской забег Impulse',
    'Открытая фотопрогулка по Минску',
    'Встречаемся на выходных',
    'Новая неделя — новые маршруты'
);

INSERT INTO news (title, content, image_url, created_at, author_id)
SELECT seed.title, seed.content, seed.image_url, seed.created_at, author.id
FROM (VALUES
    ('Первый городской забег Impulse', 'Приглашаем на лёгкую пробежку по центру Минска. Подойдёт любой уровень подготовки. Берите воду и хорошее настроение!', '/media/news/city-run.jpg', TIMESTAMP '2026-06-10 10:00:00', '+375291000003'),
    ('Открытая фотопрогулка по Минску', 'Встречаемся у Верхнего города, гуляем без спешки и делимся любимыми местами для съёмки. Камера или телефон — на ваш выбор.', '/media/news/photo-walk.jpg', TIMESTAMP '2026-06-12 15:30:00', '+375291000002'),
    ('Встречаемся на выходных', 'Предлагаем устроить пикник и познакомиться с участниками сообщества. Подробности и время — в мероприятии ниже.', '/media/news/weekend-meetup.jpg', TIMESTAMP '2026-06-14 12:00:00', '+375291000001'),
    ('Новая неделя — новые маршруты', 'Поделитесь любимым маршрутом для прогулки или пробежки в комментариях. Соберём идеи для следующих встреч.', '/media/news/routes.jpg', TIMESTAMP '2026-06-16 09:00:00', '+375291000003')
) AS seed(title, content, image_url, created_at, author_phone)
JOIN users author ON author.phone = seed.author_phone;

DELETE FROM event_participants WHERE event_id IN (
    SELECT id FROM event WHERE title IN (
        'Пробежка по набережной',
        'Фотопрогулка: Верхний город',
        'Пикник в парке Победы',
        'Знакомство с Impulse'
    )
);

DELETE FROM event WHERE title IN (
    'Пробежка по набережной',
    'Фотопрогулка: Верхний город',
    'Пикник в парке Победы',
    'Знакомство с Impulse'
);

INSERT INTO event (title, description, start_date_time, end_date_time, address, latitude, longitude, image_url, visibility, author_id)
SELECT seed.title, seed.description, seed.start_date_time, seed.end_date_time, seed.address, seed.latitude, seed.longitude, seed.image_url, seed.visibility, author.id
FROM (VALUES
    ('Пробежка по набережной', 'Спокойный темп, около 5 км. Можно присоединиться на любой части маршрута.', TIMESTAMP '2027-07-10 18:30:00', TIMESTAMP '2027-07-10 20:00:00', 'Набережная Свислочи, Минск', 53.9012, 27.5618, '/media/events/river-run.jpg', 'PUBLIC', '+375291000003'),
    ('Фотопрогулка: Верхний город', 'Гуляем по историческому центру и делаем фотографии. Возьмите телефон или фотоаппарат.', TIMESTAMP '2027-07-12 12:00:00', TIMESTAMP '2027-07-12 14:00:00', 'Ратуша, Минск', 53.9023, 27.5581, '/media/events/old-town.jpg', 'PUBLIC', '+375291000002'),
    ('Пикник в парке Победы', 'Неформальная встреча участников сообщества. Каждый может захватить что-нибудь к общему столу.', TIMESTAMP '2027-07-18 13:00:00', TIMESTAMP '2027-07-18 16:00:00', 'Парк Победы, Минск', 53.9365, 27.4968, '/media/events/picnic.jpg', 'PUBLIC', '+375291000001'),
    ('Знакомство с Impulse', 'Небольшая встреча для новых участников: расскажем о приложении и планах сообщества.', TIMESTAMP '2027-07-20 19:00:00', TIMESTAMP '2027-07-20 20:00:00', 'Площадь Свободы, Минск', 53.9028, 27.5562, '/media/events/impulse-meetup.jpg', 'PUBLIC', '+375291000001')
) AS seed(title, description, start_date_time, end_date_time, address, latitude, longitude, image_url, visibility, author_phone)
JOIN users author ON author.phone = seed.author_phone;

INSERT INTO event_participants (event_id, user_id)
SELECT e.id, u.id
FROM event e
JOIN users u ON u.phone IN ('+375291000001', '+375291000002', '+375291000003')
WHERE e.title IN ('Пробежка по набережной', 'Фотопрогулка: Верхний город')
ON CONFLICT DO NOTHING;

COMMIT;
