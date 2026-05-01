-- ════════════════════════════════════════════════════════
-- V1__init_schema.sql
-- NexaCity — начальная схема базы данных
-- Flyway migration — все 20 таблиц
-- ════════════════════════════════════════════════════════

-- ── Extensions ──────────────────────────────────────────
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pg_trgm";

-- ── ENUM типы ───────────────────────────────────────────
CREATE TYPE user_role         AS ENUM ('USER','SELLER','DRIVER','COURIER','ADMIN');
CREATE TYPE module_type       AS ENUM ('MARKET','FOOD','EDU','EVENT','RENTAL');
CREATE TYPE order_type        AS ENUM ('MARKET','FOOD','TAXI','EVENT');
CREATE TYPE order_status      AS ENUM ('PENDING','CONFIRMED','PREPARING','DELIVERING','DONE','CANCELLED');
CREATE TYPE payment_method    AS ENUM ('CARD','CASH','NEXACOINS','SBERPAY');
CREATE TYPE car_class         AS ENUM ('ECONOMY','COMFORT','BUSINESS','MINIVAN');
CREATE TYPE ride_status       AS ENUM ('SEARCHING','ACCEPTED','ARRIVING','IN_RIDE','DONE','CANCELLED');
CREATE TYPE rental_type       AS ENUM ('APARTMENT','ROOM','HOUSE','STUDIO','HOSTEL');
CREATE TYPE rental_period     AS ENUM ('SHORT','LONG');
CREATE TYPE event_type        AS ENUM ('CONCERT','THEATER','CINEMA','SPORT','EXHIBITION','STANDUP','FESTIVAL');
CREATE TYPE ticket_status     AS ENUM ('BOOKED','USED','CANCELLED','REFUNDED');
CREATE TYPE course_level      AS ENUM ('BEGINNER','INTERMEDIATE','ADVANCED');
CREATE TYPE post_type         AS ENUM ('TEXT','IMAGE','VIDEO','STORY','REPOST');
CREATE TYPE message_type      AS ENUM ('TEXT','IMAGE','FILE','LOCATION','ORDER_CARD','TICKET_CARD');
CREATE TYPE notif_type        AS ENUM ('ORDER','TAXI','PROMO','SOCIAL','COURSE','TICKET','CHAT','SYSTEM');
CREATE TYPE discount_type     AS ENUM ('PERCENT','FIXED');
CREATE TYPE promo_scope       AS ENUM ('ALL','FOOD','MARKET','TAXI','EVENT','RENTAL');
CREATE TYPE review_target     AS ENUM ('PRODUCT','RESTAURANT','DRIVER','RENTAL','COURSE','EVENT');

-- ════════════════════════════════════════════════════════
-- 1. users
-- ════════════════════════════════════════════════════════
CREATE TABLE users (
    id              BIGSERIAL PRIMARY KEY,
    firebase_uid    VARCHAR(128) UNIQUE,
    name            VARCHAR(255) NOT NULL,
    email           VARCHAR(255) NOT NULL UNIQUE,
    phone           VARCHAR(20),
    avatar_url      TEXT,
    password_hash   VARCHAR(255),
    role            user_role    NOT NULL DEFAULT 'USER',
    is_verified     BOOLEAN      NOT NULL DEFAULT FALSE,
    is_banned       BOOLEAN      NOT NULL DEFAULT FALSE,
    nexa_coins      INT          NOT NULL DEFAULT 0,
    level           INT          NOT NULL DEFAULT 1,
    xp_points       INT          NOT NULL DEFAULT 0,
    rating          FLOAT        NOT NULL DEFAULT 0,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_users_email       ON users (email);
CREATE INDEX idx_users_firebase    ON users (firebase_uid) WHERE firebase_uid IS NOT NULL;
CREATE INDEX idx_users_role        ON users (role);

-- ════════════════════════════════════════════════════════
-- 2. categories
-- ════════════════════════════════════════════════════════
CREATE TABLE categories (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(100)  NOT NULL,
    icon_url    TEXT,
    color_hex   VARCHAR(7),
    module      module_type   NOT NULL,
    parent_id   BIGINT        REFERENCES categories(id) ON DELETE SET NULL,
    sort_order  INT           NOT NULL DEFAULT 0
);

CREATE INDEX idx_categories_module    ON categories (module);
CREATE INDEX idx_categories_parent    ON categories (parent_id);

-- ════════════════════════════════════════════════════════
-- 3. products
-- ════════════════════════════════════════════════════════
CREATE TABLE products (
    id           BIGSERIAL PRIMARY KEY,
    seller_id    BIGINT       NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    category_id  BIGINT       REFERENCES categories(id) ON DELETE SET NULL,
    title        VARCHAR(500) NOT NULL,
    description  TEXT,
    price        NUMERIC(12,2) NOT NULL,
    old_price    NUMERIC(12,2) NOT NULL DEFAULT 0,
    stock_count  INT          NOT NULL DEFAULT 0,
    rating       FLOAT        NOT NULL DEFAULT 0,
    review_count INT          NOT NULL DEFAULT 0,
    image_urls   JSONB        NOT NULL DEFAULT '[]',
    tags         JSONB        NOT NULL DEFAULT '[]',
    is_active    BOOLEAN      NOT NULL DEFAULT TRUE,
    is_featured  BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_products_seller    ON products (seller_id);
CREATE INDEX idx_products_category  ON products (category_id);
CREATE INDEX idx_products_active    ON products (is_active) WHERE is_active = TRUE;
CREATE INDEX idx_products_featured  ON products (is_featured) WHERE is_featured = TRUE;
CREATE INDEX idx_products_title_trgm ON products USING GIN (title gin_trgm_ops);

-- ════════════════════════════════════════════════════════
-- 4. orders
-- ════════════════════════════════════════════════════════
CREATE TABLE orders (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT          NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    courier_id          BIGINT          REFERENCES users(id) ON DELETE SET NULL,
    order_number        VARCHAR(32)     NOT NULL UNIQUE,
    type                order_type      NOT NULL,
    status              order_status    NOT NULL DEFAULT 'PENDING',
    items_total         NUMERIC(12,2)   NOT NULL DEFAULT 0,
    delivery_fee        NUMERIC(12,2)   NOT NULL DEFAULT 0,
    discount            NUMERIC(12,2)   NOT NULL DEFAULT 0,
    total_amount        NUMERIC(12,2)   NOT NULL DEFAULT 0,
    payment_method      payment_method,
    is_paid             BOOLEAN         NOT NULL DEFAULT FALSE,
    promo_code          VARCHAR(50),
    address_city        VARCHAR(100),
    address_street      VARCHAR(255),
    address_building    VARCHAR(50),
    address_apartment   VARCHAR(30),
    address_comment     TEXT,
    address_lat         DOUBLE PRECISION,
    address_lng         DOUBLE PRECISION,
    estimated_delivery  TIMESTAMPTZ,
    created_at          TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_orders_user      ON orders (user_id);
CREATE INDEX idx_orders_courier   ON orders (courier_id) WHERE courier_id IS NOT NULL;
CREATE INDEX idx_orders_status    ON orders (status);
CREATE INDEX idx_orders_type      ON orders (type);
CREATE INDEX idx_orders_created   ON orders (created_at DESC);

-- ════════════════════════════════════════════════════════
-- 5. order_items
-- ════════════════════════════════════════════════════════
CREATE TABLE order_items (
    id                BIGSERIAL PRIMARY KEY,
    order_id          BIGINT          NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    product_id        BIGINT          REFERENCES products(id) ON DELETE SET NULL,
    product_title     VARCHAR(500)    NOT NULL,
    product_image_url TEXT,
    unit_price        NUMERIC(12,2)   NOT NULL,
    quantity          INT             NOT NULL DEFAULT 1,
    item_total        NUMERIC(12,2)   NOT NULL,
    extras            TEXT
);

CREATE INDEX idx_order_items_order   ON order_items (order_id);
CREATE INDEX idx_order_items_product ON order_items (product_id) WHERE product_id IS NOT NULL;

-- ════════════════════════════════════════════════════════
-- 6. restaurants
-- ════════════════════════════════════════════════════════
CREATE TABLE restaurants (
    id                  BIGSERIAL PRIMARY KEY,
    owner_id            BIGINT       NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    name                VARCHAR(255) NOT NULL,
    description         TEXT,
    cuisine_type        VARCHAR(100),
    logo_url            TEXT,
    banner_url          TEXT,
    city                VARCHAR(100),
    address             TEXT,
    rating              FLOAT        NOT NULL DEFAULT 0,
    review_count        INT          NOT NULL DEFAULT 0,
    delivery_time_min   INT          NOT NULL DEFAULT 20,
    delivery_time_max   INT          NOT NULL DEFAULT 45,
    min_order_amount    NUMERIC(12,2) NOT NULL DEFAULT 0,
    delivery_fee        NUMERIC(12,2) NOT NULL DEFAULT 149,
    is_open             BOOLEAN      NOT NULL DEFAULT FALSE,
    is_verified         BOOLEAN      NOT NULL DEFAULT FALSE,
    lat                 DOUBLE PRECISION,
    lng                 DOUBLE PRECISION,
    working_hours       JSONB        NOT NULL DEFAULT '{}'
);

CREATE INDEX idx_restaurants_owner     ON restaurants (owner_id);
CREATE INDEX idx_restaurants_open      ON restaurants (is_open) WHERE is_open = TRUE;
CREATE INDEX idx_restaurants_cuisine   ON restaurants (cuisine_type);

-- ════════════════════════════════════════════════════════
-- 7. taxi_rides
-- ════════════════════════════════════════════════════════
CREATE TABLE taxi_rides (
    id                BIGSERIAL PRIMARY KEY,
    passenger_id      BIGINT       NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    driver_id         BIGINT       REFERENCES users(id) ON DELETE SET NULL,
    status            ride_status  NOT NULL DEFAULT 'SEARCHING',
    car_class         car_class    NOT NULL DEFAULT 'ECONOMY',
    from_address      TEXT,
    to_address        TEXT,
    from_lat          DOUBLE PRECISION NOT NULL,
    from_lng          DOUBLE PRECISION NOT NULL,
    to_lat            DOUBLE PRECISION,
    to_lng            DOUBLE PRECISION,
    route_polyline    TEXT,
    estimated_price   NUMERIC(10,2),
    final_price       NUMERIC(10,2),
    distance_km       DOUBLE PRECISION,
    duration_seconds  INT,
    passenger_rating  FLOAT,
    driver_rating     FLOAT,
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    finished_at       TIMESTAMPTZ
);

CREATE INDEX idx_taxi_passenger  ON taxi_rides (passenger_id);
CREATE INDEX idx_taxi_driver     ON taxi_rides (driver_id) WHERE driver_id IS NOT NULL;
CREATE INDEX idx_taxi_status     ON taxi_rides (status);

-- ════════════════════════════════════════════════════════
-- 8. rentals
-- ════════════════════════════════════════════════════════
CREATE TABLE rentals (
    id              BIGSERIAL PRIMARY KEY,
    owner_id        BIGINT       NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title           VARCHAR(500) NOT NULL,
    description     TEXT,
    type            rental_type  NOT NULL,
    rental_period   rental_period NOT NULL DEFAULT 'LONG',
    price_per_night NUMERIC(10,2) NOT NULL DEFAULT 0,
    price_per_month NUMERIC(10,2) NOT NULL DEFAULT 0,
    area_sqm        DOUBLE PRECISION,
    rooms           INT          NOT NULL DEFAULT 1,
    floor           INT,
    total_floors    INT,
    city            VARCHAR(100),
    address         TEXT,
    amenities       JSONB        NOT NULL DEFAULT '[]',
    image_urls      JSONB        NOT NULL DEFAULT '[]',
    lat             DOUBLE PRECISION,
    lng             DOUBLE PRECISION,
    rating          FLOAT        NOT NULL DEFAULT 0,
    review_count    INT          NOT NULL DEFAULT 0,
    is_available    BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_rentals_owner     ON rentals (owner_id);
CREATE INDEX idx_rentals_type      ON rentals (type);
CREATE INDEX idx_rentals_city      ON rentals (city);
CREATE INDEX idx_rentals_available ON rentals (is_available) WHERE is_available = TRUE;

-- ════════════════════════════════════════════════════════
-- 9. events
-- ════════════════════════════════════════════════════════
CREATE TABLE events (
    id              BIGSERIAL PRIMARY KEY,
    organizer_id    BIGINT       REFERENCES users(id) ON DELETE SET NULL,
    title           VARCHAR(500) NOT NULL,
    description     TEXT,
    type            event_type   NOT NULL,
    image_url       TEXT,
    banner_url      TEXT,
    venue           VARCHAR(255),
    city            VARCHAR(100),
    address         TEXT,
    lat             DOUBLE PRECISION,
    lng             DOUBLE PRECISION,
    min_price       NUMERIC(10,2) NOT NULL DEFAULT 0,
    max_price       NUMERIC(10,2) NOT NULL DEFAULT 0,
    total_tickets   INT          NOT NULL DEFAULT 0,
    sold_tickets    INT          NOT NULL DEFAULT 0,
    rating          FLOAT        NOT NULL DEFAULT 0,
    tags            JSONB        NOT NULL DEFAULT '[]',
    artists         JSONB        NOT NULL DEFAULT '[]',
    event_date      TIMESTAMPTZ  NOT NULL,
    event_end_date  TIMESTAMPTZ,
    is_featured     BOOLEAN      NOT NULL DEFAULT FALSE,
    is_cancelled    BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_events_type      ON events (type);
CREATE INDEX idx_events_date      ON events (event_date);
CREATE INDEX idx_events_city      ON events (city);
CREATE INDEX idx_events_featured  ON events (is_featured) WHERE is_featured = TRUE;
CREATE INDEX idx_events_title_trgm ON events USING GIN (title gin_trgm_ops);

-- ════════════════════════════════════════════════════════
-- 10. tickets
-- ════════════════════════════════════════════════════════
CREATE TABLE tickets (
    id            BIGSERIAL PRIMARY KEY,
    user_id       BIGINT        NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    event_id      BIGINT        NOT NULL REFERENCES events(id) ON DELETE RESTRICT,
    order_id      BIGINT        REFERENCES orders(id) ON DELETE SET NULL,
    ticket_code   VARCHAR(64)   NOT NULL UNIQUE,
    seat          VARCHAR(50),
    section       VARCHAR(50),
    status        ticket_status NOT NULL DEFAULT 'BOOKED',
    price         NUMERIC(10,2) NOT NULL,
    purchased_at  TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    used_at       TIMESTAMPTZ
);

CREATE INDEX idx_tickets_user    ON tickets (user_id);
CREATE INDEX idx_tickets_event   ON tickets (event_id);
CREATE INDEX idx_tickets_code    ON tickets (ticket_code);

-- ════════════════════════════════════════════════════════
-- 11. courses
-- ════════════════════════════════════════════════════════
CREATE TABLE courses (
    id                BIGSERIAL PRIMARY KEY,
    author_id         BIGINT       NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    category_id       BIGINT       REFERENCES categories(id) ON DELETE SET NULL,
    title             VARCHAR(500) NOT NULL,
    description       TEXT,
    image_url         TEXT,
    preview_video_url TEXT,
    level             course_level NOT NULL DEFAULT 'BEGINNER',
    lesson_count      INT          NOT NULL DEFAULT 0,
    duration_minutes  INT          NOT NULL DEFAULT 0,
    enroll_count      INT          NOT NULL DEFAULT 0,
    price             NUMERIC(10,2) NOT NULL DEFAULT 0,
    rating            FLOAT        NOT NULL DEFAULT 0,
    is_free           BOOLEAN      NOT NULL DEFAULT FALSE,
    has_certificate   BOOLEAN      NOT NULL DEFAULT FALSE,
    tags              JSONB        NOT NULL DEFAULT '[]',
    syllabus          JSONB        NOT NULL DEFAULT '[]',
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_courses_author    ON courses (author_id);
CREATE INDEX idx_courses_category  ON courses (category_id);
CREATE INDEX idx_courses_level     ON courses (level);
CREATE INDEX idx_courses_free      ON courses (is_free) WHERE is_free = TRUE;
CREATE INDEX idx_courses_title_trgm ON courses USING GIN (title gin_trgm_ops);

-- ════════════════════════════════════════════════════════
-- 12. user_courses
-- ════════════════════════════════════════════════════════
CREATE TABLE user_courses (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT      NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    course_id           BIGINT      NOT NULL REFERENCES courses(id) ON DELETE CASCADE,
    progress_percent    INT         NOT NULL DEFAULT 0,
    current_lesson      INT         NOT NULL DEFAULT 0,
    xp_earned           INT         NOT NULL DEFAULT 0,
    is_completed        BOOLEAN     NOT NULL DEFAULT FALSE,
    has_certificate     BOOLEAN     NOT NULL DEFAULT FALSE,
    completed_lessons   JSONB       NOT NULL DEFAULT '[]',
    enrolled_at         TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    completed_at        TIMESTAMPTZ,
    last_activity_at    TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (user_id, course_id)
);

CREATE INDEX idx_user_courses_user   ON user_courses (user_id);
CREATE INDEX idx_user_courses_course ON user_courses (course_id);

-- ════════════════════════════════════════════════════════
-- 13. posts
-- ════════════════════════════════════════════════════════
CREATE TABLE posts (
    id              BIGSERIAL PRIMARY KEY,
    author_id       BIGINT      NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    repost_id       BIGINT      REFERENCES posts(id) ON DELETE SET NULL,
    text            TEXT,
    media_urls      JSONB       NOT NULL DEFAULT '[]',
    type            post_type   NOT NULL DEFAULT 'TEXT',
    like_count      INT         NOT NULL DEFAULT 0,
    comment_count   INT         NOT NULL DEFAULT 0,
    share_count     INT         NOT NULL DEFAULT 0,
    view_count      INT         NOT NULL DEFAULT 0,
    is_public       BOOLEAN     NOT NULL DEFAULT TRUE,
    is_liked_by_me  BOOLEAN     NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    edited_at       TIMESTAMPTZ
);

CREATE INDEX idx_posts_author   ON posts (author_id);
CREATE INDEX idx_posts_created  ON posts (created_at DESC);
CREATE INDEX idx_posts_public   ON posts (is_public) WHERE is_public = TRUE;

-- ════════════════════════════════════════════════════════
-- 14. comments
-- ════════════════════════════════════════════════════════
CREATE TABLE comments (
    id                BIGSERIAL PRIMARY KEY,
    post_id           BIGINT      NOT NULL REFERENCES posts(id) ON DELETE CASCADE,
    author_id         BIGINT      NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    parent_comment_id BIGINT      REFERENCES comments(id) ON DELETE CASCADE,
    text              TEXT        NOT NULL,
    like_count        INT         NOT NULL DEFAULT 0,
    created_at        TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_comments_post    ON comments (post_id);
CREATE INDEX idx_comments_author  ON comments (author_id);
CREATE INDEX idx_comments_parent  ON comments (parent_comment_id) WHERE parent_comment_id IS NOT NULL;

-- ════════════════════════════════════════════════════════
-- 15. reviews
-- ════════════════════════════════════════════════════════
CREATE TABLE reviews (
    id           BIGSERIAL PRIMARY KEY,
    author_id    BIGINT        NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    target_type  review_target NOT NULL,
    target_id    BIGINT        NOT NULL,
    order_id     BIGINT        REFERENCES orders(id) ON DELETE SET NULL,
    text         TEXT,
    rating       FLOAT         NOT NULL,
    images       JSONB         NOT NULL DEFAULT '[]',
    like_count   INT           NOT NULL DEFAULT 0,
    created_at   TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_reviews_author  ON reviews (author_id);
CREATE INDEX idx_reviews_target  ON reviews (target_type, target_id);
CREATE INDEX idx_reviews_order   ON reviews (order_id) WHERE order_id IS NOT NULL;

-- ════════════════════════════════════════════════════════
-- 16. messages
-- ════════════════════════════════════════════════════════
CREATE TABLE messages (
    id           BIGSERIAL PRIMARY KEY,
    chat_id      BIGINT       NOT NULL,
    sender_id    BIGINT       NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    text         TEXT,
    media_url    TEXT,
    type         message_type NOT NULL DEFAULT 'TEXT',
    is_read      BOOLEAN      NOT NULL DEFAULT FALSE,
    is_delivered BOOLEAN      NOT NULL DEFAULT FALSE,
    reply_to_id  BIGINT       REFERENCES messages(id) ON DELETE SET NULL,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    edited_at    TIMESTAMPTZ
);

CREATE INDEX idx_messages_chat    ON messages (chat_id, created_at ASC);
CREATE INDEX idx_messages_sender  ON messages (sender_id);
CREATE INDEX idx_messages_unread  ON messages (chat_id, is_read) WHERE is_read = FALSE;

-- ════════════════════════════════════════════════════════
-- 17. notifications
-- ════════════════════════════════════════════════════════
CREATE TABLE notifications (
    id         BIGSERIAL PRIMARY KEY,
    user_id    BIGINT      NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title      VARCHAR(255) NOT NULL,
    body       TEXT,
    image_url  TEXT,
    type       notif_type  NOT NULL DEFAULT 'SYSTEM',
    deep_link  TEXT,
    data       JSONB       NOT NULL DEFAULT '{}',
    is_read    BOOLEAN     NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_notif_user    ON notifications (user_id, created_at DESC);
CREATE INDEX idx_notif_unread  ON notifications (user_id, is_read) WHERE is_read = FALSE;

-- ════════════════════════════════════════════════════════
-- 18. cart
-- ════════════════════════════════════════════════════════
CREATE TABLE cart (
    id                BIGSERIAL PRIMARY KEY,
    user_id           BIGINT       NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    product_id        BIGINT       NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    restaurant_id     BIGINT       REFERENCES restaurants(id) ON DELETE CASCADE,
    quantity          INT          NOT NULL DEFAULT 1,
    unit_price        NUMERIC(12,2) NOT NULL,
    selected_options  JSONB        NOT NULL DEFAULT '{}',
    added_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    UNIQUE (user_id, product_id)
);

CREATE INDEX idx_cart_user ON cart (user_id);

-- ════════════════════════════════════════════════════════
-- 19. addresses
-- ════════════════════════════════════════════════════════
CREATE TABLE addresses (
    id            BIGSERIAL PRIMARY KEY,
    user_id       BIGINT       NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    label         VARCHAR(50)  NOT NULL DEFAULT 'Другое',
    city          VARCHAR(100),
    street        VARCHAR(255),
    building      VARCHAR(50),
    apartment     VARCHAR(30),
    entrance      VARCHAR(20),
    floor         VARCHAR(10),
    intercom_code VARCHAR(20),
    comment       TEXT,
    lat           DOUBLE PRECISION,
    lng           DOUBLE PRECISION,
    is_default    BOOLEAN      NOT NULL DEFAULT FALSE
);

CREATE INDEX idx_addresses_user ON addresses (user_id);

-- ════════════════════════════════════════════════════════
-- 20. promo_codes
-- ════════════════════════════════════════════════════════
CREATE TABLE promo_codes (
    id                BIGSERIAL PRIMARY KEY,
    code              VARCHAR(50)    NOT NULL UNIQUE,
    discount_type     discount_type  NOT NULL,
    applicable_to     promo_scope    NOT NULL DEFAULT 'ALL',
    discount_value    NUMERIC(10,2)  NOT NULL,
    min_order_amount  NUMERIC(10,2)  NOT NULL DEFAULT 0,
    usage_limit       INT            NOT NULL DEFAULT 1,
    used_count        INT            NOT NULL DEFAULT 0,
    user_id           BIGINT         REFERENCES users(id) ON DELETE CASCADE,
    expires_at        TIMESTAMPTZ    NOT NULL,
    is_active         BOOLEAN        NOT NULL DEFAULT TRUE
);

CREATE INDEX idx_promo_code   ON promo_codes (code);
CREATE INDEX idx_promo_active ON promo_codes (is_active) WHERE is_active = TRUE;

-- ════════════════════════════════════════════════════════
-- Trigger: auto-update updated_at
-- ════════════════════════════════════════════════════════
CREATE OR REPLACE FUNCTION update_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_users_updated_at
    BEFORE UPDATE ON users
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();

CREATE TRIGGER trg_orders_updated_at
    BEFORE UPDATE ON orders
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();
