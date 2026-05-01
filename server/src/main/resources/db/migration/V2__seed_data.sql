-- ════════════════════════════════════════════════════════
-- V2__seed_data.sql
-- Начальные данные: категории, промокоды, тестовые пользователи
-- ════════════════════════════════════════════════════════

-- ── Категории маркетплейса ───────────────────────────────
INSERT INTO categories (name, icon_url, color_hex, module, sort_order) VALUES
('Электроника',     '/icons/electronics.svg',  '#007AFF', 'MARKET', 1),
('Одежда',          '/icons/clothing.svg',     '#FF2D55', 'MARKET', 2),
('Дом и сад',       '/icons/home.svg',         '#30D158', 'MARKET', 3),
('Спорт',           '/icons/sport.svg',        '#FF9F0A', 'MARKET', 4),
('Красота',         '/icons/beauty.svg',       '#FF453A', 'MARKET', 5),
('Книги',           '/icons/books.svg',        '#5E5CE6', 'MARKET', 6),
('Игрушки',         '/icons/toys.svg',         '#FFD60A', 'MARKET', 7),
('Авто',            '/icons/auto.svg',         '#636366', 'MARKET', 8);

-- Подкатегории электроники
INSERT INTO categories (name, color_hex, module, parent_id, sort_order)
SELECT 'Смартфоны',    '#007AFF', 'MARKET', id, 1 FROM categories WHERE name = 'Электроника';
INSERT INTO categories (name, color_hex, module, parent_id, sort_order)
SELECT 'Ноутбуки',     '#007AFF', 'MARKET', id, 2 FROM categories WHERE name = 'Электроника';
INSERT INTO categories (name, color_hex, module, parent_id, sort_order)
SELECT 'Наушники',     '#007AFF', 'MARKET', id, 3 FROM categories WHERE name = 'Электроника';
INSERT INTO categories (name, color_hex, module, parent_id, sort_order)
SELECT 'Планшеты',     '#007AFF', 'MARKET', id, 4 FROM categories WHERE name = 'Электроника';

-- ── Категории еды ──────────────────────────────────────
INSERT INTO categories (name, icon_url, color_hex, module, sort_order) VALUES
('Пицца',       '/icons/pizza.svg',    '#FF9F0A', 'FOOD', 1),
('Суши',        '/icons/sushi.svg',    '#FF2D55', 'FOOD', 2),
('Бургеры',     '/icons/burger.svg',   '#FF9F0A', 'FOOD', 3),
('Китайская',   '/icons/chinese.svg',  '#FF453A', 'FOOD', 4),
('Грузинская',  '/icons/georgian.svg', '#30D158', 'FOOD', 5),
('Десерты',     '/icons/dessert.svg',  '#FFD60A', 'FOOD', 6);

-- ── Категории курсов ───────────────────────────────────
INSERT INTO categories (name, icon_url, color_hex, module, sort_order) VALUES
('Программирование', '/icons/code.svg',    '#007AFF', 'EDU', 1),
('Дизайн',           '/icons/design.svg',  '#5E5CE6', 'EDU', 2),
('Маркетинг',        '/icons/market.svg',  '#FF9F0A', 'EDU', 3),
('Бизнес',           '/icons/biz.svg',     '#30D158', 'EDU', 4),
('Языки',            '/icons/lang.svg',    '#FF2D55', 'EDU', 5);

-- ── Тестовые пользователи (пароль: Test1234!) ─────────────
-- BCrypt hash для "Test1234!"
INSERT INTO users (name, email, phone, password_hash, role, is_verified, nexa_coins, level, xp_points) VALUES
('Алексей Иванов',   'admin@nexacity.ru',   '+79991234560', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TsG.7MkAqD2GKN6Yj', 'ADMIN',   TRUE, 1000, 10, 5000),
('Мария Петрова',    'seller@nexacity.ru',  '+79991234561', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TsG.7MkAqD2GKN6Yj', 'SELLER',  TRUE,  500,  5, 2000),
('Дмитрий Сидоров',  'driver@nexacity.ru',  '+79991234562', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TsG.7MkAqD2GKN6Yj', 'DRIVER',  TRUE,  200,  3, 1000),
('Анна Козлова',     'user@nexacity.ru',    '+79991234563', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TsG.7MkAqD2GKN6Yj', 'USER',    TRUE,   50,  1,  100),
('Иван Курьеров',    'courier@nexacity.ru', '+79991234564', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TsG.7MkAqD2GKN6Yj', 'COURIER', TRUE,  100,  2,  500);

-- ── Промокоды ──────────────────────────────────────────
INSERT INTO promo_codes (code, discount_type, applicable_to, discount_value, min_order_amount, usage_limit, expires_at) VALUES
('NEXA10',   'PERCENT', 'ALL',    10, 500,  1000, NOW() + INTERVAL '90 days'),
('FOOD20',   'PERCENT', 'FOOD',   20, 300,   500, NOW() + INTERVAL '30 days'),
('TAXI50',   'FIXED',   'TAXI',   50, 200,   200, NOW() + INTERVAL '14 days'),
('MARKET15', 'PERCENT', 'MARKET', 15, 1000,  300, NOW() + INTERVAL '60 days'),
('NEWUSER',  'PERCENT', 'ALL',    30, 0,    9999, NOW() + INTERVAL '365 days');
