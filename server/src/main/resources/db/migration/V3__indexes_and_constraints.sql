-- ════════════════════════════════════════════════════════
-- V3__indexes_and_constraints.sql
-- Дополнительные индексы для часто используемых запросов
-- ════════════════════════════════════════════════════════

-- Составной индекс для ленты соцсети (публичные посты, свежие)
CREATE INDEX IF NOT EXISTS idx_posts_feed
    ON posts (is_public, created_at DESC)
    WHERE is_public = TRUE;

-- Индекс для активных заказов пользователя
CREATE INDEX IF NOT EXISTS idx_orders_active
    ON orders (user_id, status)
    WHERE status NOT IN ('DONE', 'CANCELLED');

-- Индекс для поиска рейтинга продуктов в категории
CREATE INDEX IF NOT EXISTS idx_products_category_rating
    ON products (category_id, rating DESC)
    WHERE is_active = TRUE;

-- Индекс для непрочитанных уведомлений (badge counter)
CREATE INDEX IF NOT EXISTS idx_notif_badge
    ON notifications (user_id)
    WHERE is_read = FALSE;

-- Поиск ближайших ресторанов (lat/lng — упрощённо без PostGIS)
CREATE INDEX IF NOT EXISTS idx_restaurants_coords
    ON restaurants (lat, lng)
    WHERE is_open = TRUE;

-- Поиск активных поездок водителя
CREATE INDEX IF NOT EXISTS idx_taxi_driver_active
    ON taxi_rides (driver_id, status)
    WHERE status IN ('ACCEPTED', 'ARRIVING', 'IN_RIDE');

-- Курсы пользователя для ProgressBar
CREATE INDEX IF NOT EXISTS idx_user_courses_progress
    ON user_courses (user_id, is_completed, progress_percent);

-- Полнотекстовый поиск по продуктам (GIN для ускорения LIKE)
CREATE INDEX IF NOT EXISTS idx_products_search
    ON products USING GIN (to_tsvector('russian', coalesce(title, '') || ' ' || coalesce(description, '')));

-- Частичный индекс для избранных событий
CREATE INDEX IF NOT EXISTS idx_events_upcoming_featured
    ON events (event_date ASC, is_featured DESC)
    WHERE is_cancelled = FALSE AND event_date > NOW();

-- Constraint: количество проданных билетов не превышает общее
ALTER TABLE events
    ADD CONSTRAINT chk_tickets_sold
    CHECK (sold_tickets <= total_tickets);

-- Constraint: цена не отрицательная
ALTER TABLE products
    ADD CONSTRAINT chk_price_positive CHECK (price >= 0);

ALTER TABLE orders
    ADD CONSTRAINT chk_total_positive CHECK (total_amount >= 0);

-- Constraint: прогресс курса 0..100
ALTER TABLE user_courses
    ADD CONSTRAINT chk_progress_range CHECK (progress_percent BETWEEN 0 AND 100);

-- Constraint: рейтинг 0..5
ALTER TABLE reviews
    ADD CONSTRAINT chk_rating_range CHECK (rating BETWEEN 0 AND 5);
