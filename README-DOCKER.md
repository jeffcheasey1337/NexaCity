# 🐳 NexaCity Docker

## Быстрый старт

```bash
# 1. Клонировать и перейти в папку
git clone https://github.com/your/nexacity.git && cd nexacity

# 2. Создать .env из примера
make init
# или: cp .env.example .env

# 3. Отредактировать .env — заполнить пароли и ключи
nano .env

# 4. Запустить dev окружение
make dev
# API: http://localhost:8080
# Mailhog UI: http://localhost:8025
# Swagger: http://localhost:8080/swagger-ui.html
```

---

## Архитектура контейнеров

```
Internet
    │
    ▼
┌─────────────────────┐
│   Nginx :80/:443    │  reverse proxy + SSL
│   (nexacity-nginx)  │  rate limiting
└──────────┬──────────┘
           │
           ▼
┌─────────────────────┐
│  Spring Boot :8080  │  REST API + WebSocket
│   (nexacity-api)    │
└──────┬──────┬───────┘
       │      │
  ┌────▼──┐ ┌─▼──────┐
  │Postgres│ │ Redis  │
  │  :5432 │ │  :6379 │
  └────────┘ └────────┘

Dev only:
┌──────────────┐
│  Mailhog     │  SMTP :1025
│  Web UI :8025│
└──────────────┘
```

---

## Команды

| Команда | Описание |
|---------|----------|
| `make dev` | Dev окружение (с Mailhog, hot-reload) |
| `make prod` | Production окружение |
| `make stop` | Остановить все |
| `make logs` | Логи API в реальном времени |
| `make health` | Проверить здоровье сервисов |
| `make db-shell` | psql консоль |
| `make db-dump` | Дамп базы данных |
| `make redis-shell` | redis-cli |
| `make rebuild` | Пересобрать образ |

---

## Переменные окружения

| Переменная | По умолчанию | Описание |
|------------|-------------|----------|
| `POSTGRES_PASSWORD` | — | **Обязательно** |
| `REDIS_PASSWORD` | — | **Обязательно** |
| `JWT_SECRET` | — | **Обязательно**, мин. 32 символа |
| `MAIL_HOST` | `mailhog` (dev) | SMTP хост |
| `MAIL_PASSWORD` | — | Пароль SMTP |
| `APP_BASE_URL` | `http://localhost` | Базовый URL для ссылок в письмах |
| `SPRING_PROFILE` | `prod` | `prod` или `dev` |

---

## Production деплой

### 1. Сервер (Ubuntu 22.04)

```bash
# Установить Docker
curl -fsSL https://get.docker.com | sh
sudo usermod -aG docker $USER

# Установить Docker Compose v2
sudo apt install docker-compose-plugin
```

### 2. SSL сертификат (Let's Encrypt)

```bash
# Получить сертификат
docker run --rm -v $(pwd)/docker/nginx/certs:/etc/letsencrypt \
  -p 80:80 certbot/certbot certonly \
  --standalone -d api.nexacity.ru \
  --email admin@nexacity.ru --agree-tos

# Скопировать в нужное место
cp docker/nginx/certs/live/api.nexacity.ru/fullchain.pem docker/nginx/certs/
cp docker/nginx/certs/live/api.nexacity.ru/privkey.pem   docker/nginx/certs/
```

### 3. Запустить

```bash
# Заполнить .env
cp .env.example .env && nano .env

# Запустить production
make prod

# Проверить
make health
```

### 4. Авто-обновление SSL (cron)

```bash
# Добавить в crontab: crontab -e
0 3 * * 1 cd /opt/nexacity && docker compose run --rm certbot renew && make restart
```

---

## Мониторинг

- **Health:** `GET /actuator/health`
- **Metrics:** `GET /actuator/metrics`
- **Prometheus:** `GET /actuator/prometheus`
- **Logs:** `make logs` или `docker compose logs -f`

---

## Android подключение к dev серверу

В эмуляторе `10.0.2.2` — это `localhost` хост-машины:

```java
// android/app/build.gradle (debug)
buildConfigField "String", "BASE_URL", '"http://10.0.2.2:8080/api/v1/"'
```

На физическом устройстве — IP хост-машины в локальной сети:
```java
buildConfigField "String", "BASE_URL", '"http://192.168.1.100:8080/api/v1/"'
```
