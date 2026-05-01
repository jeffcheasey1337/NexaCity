# 🌆 NexaCity
## Android (Java 17) + Spring Boot 3 | Дипломный проект

---

## 📁 Структура проекта

```
NexaCity/
├── android/                              ← Android-приложение
│   ├── settings.gradle
│   └── app/
│       ├── build.gradle                  ← все зависимости
│       └── src/main/
│           ├── AndroidManifest.xml
│           ├── java/com/nexacity/app/
│           │   ├── NexaCityApp.java          Application + FCM каналы
│           │   ├── MainActivity.java         NavComponent + edge-to-edge
│           │   ├── api/
│           │   │   ├── NexaCityApi.java      55 Retrofit эндпоинтов
│           │   │   └── RetrofitClient.java   Singleton + Auth + Token refresh
│           │   ├── db/
│           │   │   ├── DatabaseAndDaos.java  NexaCityDatabase + 16 DAOs
│           │   │   └── entity/AllEntities.java  20 Room сущностей
│           │   ├── model/Models.java         Все POJO модели
│           │   ├── utils/
│           │   │   ├── Utils.java            Resource<T> + SessionManager
│           │   ├── ui/
│           │   │   ├── auth/AuthScreens.java LoginActivity + RegisterActivity + AuthViewModel
│           │   │   └── home/HomeAndMain.java MainActivity + HomeFragment + HomeViewModel
│           │   └── viewmodel/              (остальные VM — следующий файл)
│           └── res/
│               ├── layout/               11 XML макетов (login, main, home, market, profile…)
│               ├── navigation/nav_graph.xml  35 экранов + SafeArgs
│               ├── values/
│               │   ├── colors.xml        iOS 26 palette
│               │   └── styles.xml        Liquid Glass тема + типографика
│               └── menu/bottom_nav_menu.xml
│
└── server/                               ← Spring Boot API
    ├── build.gradle
    └── src/main/
        ├── resources/application.yml
        └── java/com/nexacity/server/
            └── ServerCode.java           Application + JPA Entities + Repositories
                                          + AuthService + JwtService + SecurityConfig
                                          + GlobalExceptionHandler + Controllers
```

---

## 🛠 Технический стек

### Android
| Что | Чем |
|-----|-----|
| Язык | Java 17 |
| Архитектура | MVVM + Repository Pattern |
| БД локальная | Room 2.6 — 20 таблиц, 16 DAO |
| REST | Retrofit 2 + OkHttp 4 — 55 эндпоинтов |
| Авторизация | Firebase Auth + Google Sign-In + Biometric |
| Push | Firebase Cloud Messaging (5 каналов) |
| Карты | Google Maps SDK + Location API |
| Навигация | Navigation Component + SafeArgs — 35 экранов |
| Изображения | Glide 4 |
| Анимации | Lottie |
| Скелетон | Shimmer |
| Шифрование | EncryptedSharedPreferences |
| QR | ZXing |
| Графики | MPAndroidChart (Admin панель) |

### Backend
| Что | Чем |
|-----|-----|
| Язык | Java 17 |
| Framework | Spring Boot 3.2 |
| БД | PostgreSQL + Spring Data JPA |
| Авторизация | JWT (jjwt 0.12) + Spring Security |
| Firebase | Firebase Admin SDK |
| Миграции | Flyway |
| Лоубойлер | Lombok + MapStruct |

---

## 🗄 База данных — 20 таблиц

| # | Таблица | Назначение |
|---|---------|-----------|
| 1 | `users` | Пользователи — роль, XP, NexaCoins, уровень |
| 2 | `categories` | Категории маркета/еды/курсов/событий |
| 3 | `products` | Товары маркетплейса |
| 4 | `orders` | Все заказы (маркет, еда, такси, события) |
| 5 | `order_items` | Позиции заказов |
| 6 | `restaurants` | Рестораны и кафе |
| 7 | `taxi_rides` | Поездки такси |
| 8 | `rentals` | Объявления аренды |
| 9 | `events` | События афиши |
| 10 | `tickets` | Билеты с QR-кодом |
| 11 | `courses` | Курсы обучения |
| 12 | `user_courses` | Прогресс + XP по курсам |
| 13 | `posts` | Посты соцсети |
| 14 | `comments` | Комментарии к постам |
| 15 | `reviews` | Отзывы (товары/рестораны/водители/курсы) |
| 16 | `messages` | Сообщения чата |
| 17 | `notifications` | Push-уведомления (локальный кэш) |
| 18 | `cart` | Корзина |
| 19 | `addresses` | Адреса доставки |
| 20 | `promo_codes` | Промокоды и скидки |

---

## 👥 Роли пользователей (5 ролей)

| Роль | Доступ |
|------|-------|
| USER | Покупки, еда, такси, курсы, события, аренда, соцсеть |
| SELLER | + управление товарами, статистика продаж |
| DRIVER | + приём поездок, GPS трекинг, рейтинг |
| COURIER | + приём заказов доставки еды |
| ADMIN | + полная панель: пользователи, споры, модерация, графики |

---

## 🚀 Запуск

### Сервер
```bash
# 1. Создать БД
createdb nexacity

# 2. Настроить application.yml (DB credentials, JWT secret)

# 3. Добавить firebase-service-account.json в resources/

# 4. Запустить
cd server && ./gradlew bootRun

# API: http://localhost:8080/api/v1/
```

### Android
```
1. Открыть android/ в Android Studio Hedgehog+
2. Добавить google-services.json → android/app/
3. В build.gradle прописать Maps API key
4. Run → AVD (API 26+) или физическое устройство
   (эмулятор: BASE_URL = http://10.0.2.2:8080/api/v1/ — уже настроено)
```

---

## 🎓 Что показывать на защите

1. **MVVM архитектура** — LiveData, ViewModel, Repository
2. **20 таблиц Room** с FK, индексами, связями
3. **55 REST эндпоинтов** — Retrofit + OkHttp + автообновление токена
4. **Spring Boot сервер** — JWT, Spring Security, роли
5. **Firebase Auth** — email/пароль + Google Sign-In + Biometric
6. **iOS 26 Liquid Glass** — кастомная Material тема
7. **Navigation Component** — 35 экранов, SafeArgs, deep links
8. **Offline режим** — Room кэш, синхронизация
9. **FCM Push** — 5 каналов уведомлений
10. **Шифрование** — EncryptedSharedPreferences, JWT
