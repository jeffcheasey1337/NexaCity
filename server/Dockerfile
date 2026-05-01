# ════════════════════════════════════════════════════════
# Stage 1: Build
# ════════════════════════════════════════════════════════
FROM gradle:8.5-jdk17-alpine AS builder

WORKDIR /build

# Копируем только gradle-файлы сначала (кэш зависимостей)
COPY build.gradle settings.gradle ./
COPY gradle ./gradle

# Скачать зависимости (кэшируется если build.gradle не менялся)
RUN gradle dependencies --no-daemon 2>/dev/null || true

# Копируем исходники и собираем
COPY src ./src
RUN gradle bootJar --no-daemon -x test

# ════════════════════════════════════════════════════════
# Stage 2: Runtime — минимальный образ
# ════════════════════════════════════════════════════════
FROM eclipse-temurin:17-jre-alpine AS runtime

# Безопасность: не root
RUN addgroup -S nexacity && adduser -S nexacity -G nexacity

WORKDIR /app

# Копируем jar из builder
COPY --from=builder /build/build/libs/*.jar app.jar

# Firebase credentials (монтируется через volume)
RUN mkdir -p /app/config && chown nexacity:nexacity /app/config

# JVM tuning для контейнера
ENV JAVA_OPTS="\
  -XX:+UseContainerSupport \
  -XX:MaxRAMPercentage=75.0 \
  -XX:+UseG1GC \
  -XX:+HeapDumpOnOutOfMemoryError \
  -XX:HeapDumpPath=/app/logs/heap.hprof \
  -Djava.security.egd=file:/dev/./urandom \
  -Dspring.backgroundpreinitializer.ignore=true"

# Логи и хипдампы
RUN mkdir -p /app/logs && chown nexacity:nexacity /app/logs

USER nexacity
EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
  CMD wget -qO- http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
