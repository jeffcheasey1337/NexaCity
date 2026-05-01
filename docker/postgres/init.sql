-- ════════════════════════════════════════════════════════
-- PostgreSQL init script — выполняется при первом запуске
-- ════════════════════════════════════════════════════════

-- UUID функции
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Полнотекстовый поиск (для поиска по товарам/событиям)
CREATE EXTENSION IF NOT EXISTS "pg_trgm";

-- Роль для read-only доступа (мониторинг)
DO $$
BEGIN
  IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'nexacity_readonly') THEN
    CREATE ROLE nexacity_readonly LOGIN PASSWORD 'readonly_password';
    GRANT CONNECT ON DATABASE nexacity TO nexacity_readonly;
    GRANT USAGE ON SCHEMA public TO nexacity_readonly;
    GRANT SELECT ON ALL TABLES IN SCHEMA public TO nexacity_readonly;
    ALTER DEFAULT PRIVILEGES IN SCHEMA public
      GRANT SELECT ON TABLES TO nexacity_readonly;
  END IF;
END
$$;

-- Настройки производительности
ALTER SYSTEM SET shared_buffers = '256MB';
ALTER SYSTEM SET effective_cache_size = '768MB';
ALTER SYSTEM SET maintenance_work_mem = '64MB';
ALTER SYSTEM SET checkpoint_completion_target = '0.9';
ALTER SYSTEM SET wal_buffers = '16MB';
ALTER SYSTEM SET default_statistics_target = '100';
ALTER SYSTEM SET random_page_cost = '1.1';
ALTER SYSTEM SET effective_io_concurrency = '200';
SELECT pg_reload_conf();
