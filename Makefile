# ════════════════════════════════════════════════════════
# NexaCity Makefile
# Использование: make <команда>
# ════════════════════════════════════════════════════════

.PHONY: help dev prod build stop logs clean ps health

# Цвета
GREEN  := \033[0;32m
YELLOW := \033[0;33m
NC     := \033[0m

help: ## Показать список команд
	@echo "$(GREEN)NexaCity Docker команды:$(NC)"
	@grep -E '^[a-zA-Z_-]+:.*?## .*$$' $(MAKEFILE_LIST) \
		| awk 'BEGIN {FS = ":.*?## "}; {printf "  $(YELLOW)%-18s$(NC) %s\n", $$1, $$2}'

# ── Разработка ───────────────────────────────────────────
dev: ## Запустить dev окружение (с Mailhog, hot-reload)
	@echo "$(GREEN)Starting dev environment...$(NC)"
	docker compose -f docker-compose.yml -f docker-compose.dev.yml \
		--env-file .env up --build

dev-d: ## Запустить dev в фоне
	docker compose -f docker-compose.yml -f docker-compose.dev.yml \
		--env-file .env up --build -d

# ── Продакшн ─────────────────────────────────────────────
prod: ## Запустить prod окружение
	@echo "$(GREEN)Starting production environment...$(NC)"
	docker compose --env-file .env up --build -d

build: ## Собрать образ API без запуска
	docker compose build api

rebuild: ## Пересобрать API с нуля (без кэша)
	docker compose build --no-cache api

# ── Управление ───────────────────────────────────────────
stop: ## Остановить все сервисы
	docker compose down

down-v: ## Остановить и удалить volumes (ОСТОРОЖНО: данные удалятся!)
	docker compose down -v

restart: ## Перезапустить API
	docker compose restart api

# ── Мониторинг ───────────────────────────────────────────
ps: ## Статус контейнеров
	docker compose ps

logs: ## Показать логи API (follow)
	docker compose logs -f api

logs-all: ## Показать логи всех сервисов
	docker compose logs -f

health: ## Проверить health всех сервисов
	@echo "$(GREEN)API:$(NC)"
	@curl -s http://localhost:8080/actuator/health | python3 -m json.tool 2>/dev/null || echo "API не отвечает"
	@echo "\n$(GREEN)PostgreSQL:$(NC)"
	@docker compose exec postgres pg_isready -U nexacity && echo "OK" || echo "FAIL"
	@echo "\n$(GREEN)Redis:$(NC)"
	@docker compose exec redis redis-cli -a ${REDIS_PASSWORD:-redis_secret} ping

# ── База данных ──────────────────────────────────────────
db-shell: ## Открыть psql консоль
	docker compose exec postgres psql -U nexacity -d nexacity

db-dump: ## Сделать дамп БД
	@mkdir -p backups
	docker compose exec postgres pg_dump -U nexacity nexacity \
		> backups/nexacity_$(shell date +%Y%m%d_%H%M%S).sql
	@echo "$(GREEN)Dump saved to backups/$(NC)"

db-restore: ## Восстановить из дампа: make db-restore FILE=backups/nexacity_xxx.sql
	docker compose exec -T postgres psql -U nexacity nexacity < $(FILE)

# ── Redis ────────────────────────────────────────────────
redis-shell: ## Открыть redis-cli
	docker compose exec redis redis-cli -a ${REDIS_PASSWORD:-redis_secret}

redis-flush: ## Очистить Redis (ОСТОРОЖНО!)
	docker compose exec redis redis-cli -a ${REDIS_PASSWORD:-redis_secret} FLUSHALL

# ── Очистка ──────────────────────────────────────────────
clean: ## Удалить все образы NexaCity
	docker compose down --rmi local
	docker system prune -f

# ── Инициализация ────────────────────────────────────────
init: ## Первый запуск: скопировать .env и запустить dev
	@if [ ! -f .env ]; then \
		cp .env.example .env; \
		echo "$(YELLOW)Файл .env создан. Заполни переменные и запусти make dev$(NC)"; \
	else \
		echo "$(GREEN).env уже существует$(NC)"; \
	fi
