# NexaCity — ERD диаграмма базы данных

## Домен 1: Ядро (users, categories, addresses, cart, promo_codes)

```mermaid
erDiagram
  users {
    bigint id PK
    string firebase_uid UK
    string name
    string email UK
    string phone
    string avatar_url
    enum role "USER|SELLER|DRIVER|COURIER|ADMIN"
    boolean is_verified
    boolean is_banned
    int nexa_coins
    int level
    int xp_points
    float rating
    timestamp created_at
    timestamp updated_at
  }
  categories {
    bigint id PK
    string name
    string icon_url
    string color_hex
    enum module "MARKET|FOOD|EDU|EVENT|RENTAL"
    bigint parent_id FK
    int sort_order
  }
  addresses {
    bigint id PK
    bigint user_id FK
    string label
    string city
    string street
    string building
    string apartment
    string entrance
    string intercom_code
    double lat
    double lng
    boolean is_default
  }
  cart {
    bigint id PK
    bigint user_id FK
    bigint product_id FK
    bigint restaurant_id
    int quantity
    double unit_price
    string selected_options
    timestamp added_at
  }
  promo_codes {
    bigint id PK
    string code UK
    enum discount_type "PERCENT|FIXED"
    enum applicable_to "ALL|FOOD|MARKET|TAXI|EVENT|RENTAL"
    double discount_value
    double min_order_amount
    int usage_limit
    int used_count
    bigint user_id
    timestamp expires_at
    boolean is_active
  }

  users ||--o{ addresses : "has"
  users ||--o{ cart : "fills"
  categories ||--o{ categories : "parent"
```

---

## Домен 2: Маркет и заказы (products, orders, order_items, restaurants)

```mermaid
erDiagram
  products {
    bigint id PK
    bigint seller_id FK
    bigint category_id FK
    string title
    text description
    double price
    double old_price
    int stock_count
    float rating
    int review_count
    json image_urls
    json tags
    boolean is_active
    boolean is_featured
    timestamp created_at
  }
  orders {
    bigint id PK
    bigint user_id FK
    bigint courier_id FK
    string order_number UK
    enum type "MARKET|FOOD|TAXI|EVENT"
    enum status "PENDING|CONFIRMED|PREPARING|DELIVERING|DONE|CANCELLED"
    double items_total
    double delivery_fee
    double discount
    double total_amount
    enum payment_method "CARD|CASH|NEXACOINS|SBERPAY"
    boolean is_paid
    string promo_code
    json address
    timestamp estimated_delivery
    timestamp created_at
    timestamp updated_at
  }
  order_items {
    bigint id PK
    bigint order_id FK
    bigint product_id FK
    string product_title
    double unit_price
    int quantity
    double item_total
    string extras
  }
  restaurants {
    bigint id PK
    bigint owner_id FK
    string name
    string cuisine_type
    string logo_url
    float rating
    int delivery_time_min
    int delivery_time_max
    double min_order_amount
    double delivery_fee
    boolean is_open
    boolean is_verified
    double lat
    double lng
  }

  products ||--o{ order_items : "in"
  orders   ||--o{ order_items : "contains"
  orders   }o--|| restaurants : "from"
```

---

## Домен 3: Такси, аренда, афиша (taxi_rides, rentals, events, tickets)

```mermaid
erDiagram
  taxi_rides {
    bigint id PK
    bigint passenger_id FK
    bigint driver_id FK
    enum status "SEARCHING|ACCEPTED|ARRIVING|IN_RIDE|DONE|CANCELLED"
    enum car_class "ECONOMY|COMFORT|BUSINESS|MINIVAN"
    string from_address
    string to_address
    double from_lat
    double from_lng
    double to_lat
    double to_lng
    double estimated_price
    double final_price
    double distance_km
    int duration_seconds
    float passenger_rating
    float driver_rating
    timestamp created_at
    timestamp finished_at
  }
  rentals {
    bigint id PK
    bigint owner_id FK
    string title
    text description
    enum type "APARTMENT|ROOM|HOUSE|STUDIO|HOSTEL"
    enum rental_period "SHORT|LONG"
    double price_per_night
    double price_per_month
    double area_sqm
    int rooms
    int floor
    int total_floors
    double lat
    double lng
    string city
    json amenities
    json image_urls
    float rating
    boolean is_available
  }
  events {
    bigint id PK
    bigint organizer_id FK
    string title
    text description
    enum type "CONCERT|THEATER|CINEMA|SPORT|EXHIBITION|STANDUP|FESTIVAL"
    string venue
    string city
    double lat
    double lng
    double min_price
    double max_price
    int total_tickets
    int sold_tickets
    float rating
    timestamp event_date
    timestamp event_end_date
    boolean is_featured
    boolean is_cancelled
  }
  tickets {
    bigint id PK
    bigint user_id FK
    bigint event_id FK
    bigint order_id
    string ticket_code UK
    string seat
    string section
    enum status "BOOKED|USED|CANCELLED|REFUNDED"
    double price
    timestamp purchased_at
    timestamp used_at
  }

  events ||--o{ tickets : "has"
```

---

## Домен 4: Обучение, соцсеть, чат (courses, user_courses, posts, comments, reviews, messages, notifications)

```mermaid
erDiagram
  courses {
    bigint id PK
    bigint author_id FK
    bigint category_id FK
    string title
    text description
    string image_url
    enum level "BEGINNER|INTERMEDIATE|ADVANCED"
    int lesson_count
    int duration_minutes
    int enroll_count
    double price
    float rating
    boolean is_free
    boolean has_certificate
    json tags
    timestamp created_at
  }
  user_courses {
    bigint id PK
    bigint user_id FK
    bigint course_id FK
    int progress_percent
    int current_lesson
    int xp_earned
    boolean is_completed
    boolean has_certificate
    json completed_lessons
    timestamp enrolled_at
    timestamp completed_at
    timestamp last_activity_at
  }
  posts {
    bigint id PK
    bigint author_id FK
    bigint repost_id
    text text
    json media_urls
    enum type "TEXT|IMAGE|VIDEO|STORY|REPOST"
    int like_count
    int comment_count
    int share_count
    int view_count
    boolean is_public
    boolean is_liked_by_me
    timestamp created_at
  }
  comments {
    bigint id PK
    bigint post_id FK
    bigint author_id FK
    bigint parent_comment_id
    text text
    int like_count
    timestamp created_at
  }
  reviews {
    bigint id PK
    bigint author_id FK
    bigint target_id
    bigint order_id
    enum target_type "PRODUCT|RESTAURANT|DRIVER|RENTAL|COURSE|EVENT"
    text text
    float rating
    json images
    int like_count
    timestamp created_at
  }
  messages {
    bigint id PK
    bigint chat_id
    bigint sender_id FK
    text text
    string media_url
    enum type "TEXT|IMAGE|FILE|LOCATION|ORDER_CARD|TICKET_CARD"
    boolean is_read
    boolean is_delivered
    bigint reply_to_id
    timestamp created_at
  }
  notifications {
    bigint id PK
    bigint user_id FK
    string title
    string body
    enum type "ORDER|TAXI|PROMO|SOCIAL|COURSE|TICKET|CHAT|SYSTEM"
    string deep_link
    json data
    boolean is_read
    timestamp created_at
  }

  courses      ||--o{ user_courses : "enrolled"
  posts        ||--o{ comments : "has"
```

---

## Сводная таблица — 20 таблиц

| # | Таблица | Домен | Ключевые связи |
|---|---------|-------|----------------|
| 1 | `users` | Ядро | — центральная таблица |
| 2 | `categories` | Ядро | self-join (parent_id) |
| 3 | `addresses` | Ядро | → users |
| 4 | `cart` | Ядро | → users, products |
| 5 | `promo_codes` | Ядро | → users (nullable) |
| 6 | `products` | Маркет | → users (seller), categories |
| 7 | `orders` | Заказы | → users, users (courier) |
| 8 | `order_items` | Заказы | → orders, products |
| 9 | `restaurants` | Еда | → users (owner) |
| 10 | `taxi_rides` | Такси | → users (passenger + driver) |
| 11 | `rentals` | Аренда | → users (owner) |
| 12 | `events` | Афиша | → users (organizer) |
| 13 | `tickets` | Афиша | → users, events |
| 14 | `courses` | Обучение | → users (author), categories |
| 15 | `user_courses` | Обучение | → users, courses |
| 16 | `posts` | Соцсеть | → users, posts (repost) |
| 17 | `comments` | Соцсеть | → posts, users, comments (reply) |
| 18 | `reviews` | Общее | → users; полиморфный target |
| 19 | `messages` | Чат | → users (sender) |
| 20 | `notifications` | Уведомления | → users |
