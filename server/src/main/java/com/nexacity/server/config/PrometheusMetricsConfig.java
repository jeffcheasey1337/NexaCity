// ════════════════════════════════════════════════════════
// PrometheusMetricsConfig.java — кастомные метрики
// ════════════════════════════════════════════════════════
package com.nexacity.server.config;

import io.micrometer.core.instrument.*;
import io.micrometer.core.instrument.binder.MeterBinder;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.RedisTemplate;
import com.nexacity.server.repository.*;

@Configuration
@RequiredArgsConstructor
public class PrometheusMetricsConfig {

    private final OrderRepository    orderRepo;
    private final UserRepository     userRepo;
    private final RedisTemplate<String, String> redis;

    // ── Счётчики создания заказов по типу ──────────────
    @Bean
    public Counter marketOrdersCounter(MeterRegistry registry) {
        return Counter.builder("nexacity.orders.created")
            .tag("type", "MARKET")
            .description("Создано заказов маркетплейса")
            .register(registry);
    }

    @Bean
    public Counter foodOrdersCounter(MeterRegistry registry) {
        return Counter.builder("nexacity.orders.created")
            .tag("type", "FOOD")
            .description("Создано заказов еды")
            .register(registry);
    }

    @Bean
    public Counter taxiRidesCounter(MeterRegistry registry) {
        return Counter.builder("nexacity.rides.created")
            .description("Создано поездок такси")
            .register(registry);
    }

    // ── Таймер запросов к API ─────────────────────────
    @Bean
    public Timer apiResponseTimer(MeterRegistry registry) {
        return Timer.builder("nexacity.api.response_time")
            .description("Время ответа API")
            .publishPercentiles(0.5, 0.95, 0.99)
            .register(registry);
    }

    // ── Gauge: активные WebSocket соединения ───────────
    @Bean
    public MeterBinder wsConnectionsGauge() {
        return registry -> Gauge.builder("nexacity.websocket.connections",
                () -> {
                    try {
                        Long count = redis.opsForValue()
                            .get("ws:connections:count") != null
                            ? Long.parseLong(redis.opsForValue().get("ws:connections:count"))
                            : 0L;
                        return count.doubleValue();
                    } catch (Exception e) { return 0.0; }
                })
            .description("Активные WebSocket соединения")
            .register(registry);
    }

    // ── Gauge: текущие заказы в статусе DELIVERING ─────
    @Bean
    public MeterBinder activeDeliveriesGauge() {
        return registry -> Gauge.builder("nexacity.orders.delivering",
                () -> {
                    try {
                        return (double) orderRepo
                            .countByStatus(com.nexacity.server.entity.Order.OrderStatus.DELIVERING);
                    } catch (Exception e) { return 0.0; }
                })
            .description("Заказы в доставке прямо сейчас")
            .register(registry);
    }

    // ── Gauge: всего пользователей ──────────────────────
    @Bean
    public MeterBinder totalUsersGauge() {
        return registry -> Gauge.builder("nexacity.users.total",
                () -> {
                    try { return (double) userRepo.count(); }
                    catch (Exception e) { return 0.0; }
                })
            .description("Всего зарегистрированных пользователей")
            .register(registry);
    }

    // ── Histogram: сумма заказов ────────────────────────
    @Bean
    public DistributionSummary orderAmountSummary(MeterRegistry registry) {
        return DistributionSummary.builder("nexacity.orders.amount")
            .description("Распределение сумм заказов")
            .publishPercentiles(0.5, 0.9, 0.95, 0.99)
            .baseUnit("RUB")
            .register(registry);
    }
}

// ════════════════════════════════════════════════════════
// MetricsService.java — запись метрик из сервисов
// ════════════════════════════════════════════════════════
package com.nexacity.server.config;

import io.micrometer.core.instrument.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MetricsService {

    private final MeterRegistry registry;

    public void recordOrderCreated(String type, double amount) {
        registry.counter("nexacity.orders.created", "type", type).increment();
        registry.summary("nexacity.orders.amount").record(amount);
    }

    public void recordPaymentProcessed(String provider, boolean success) {
        registry.counter("nexacity.payments.processed",
            "provider", provider,
            "success",  String.valueOf(success)).increment();
    }

    public void recordSearchQuery(String query, int resultCount) {
        registry.counter("nexacity.search.queries").increment();
        registry.gauge("nexacity.search.last_result_count",
            java.util.Collections.emptyList(), resultCount);
    }

    public void recordAuthAttempt(boolean success, String method) {
        registry.counter("nexacity.auth.attempts",
            "success", String.valueOf(success),
            "method",  method).increment();
    }

    public Timer.Sample startApiTimer() {
        return Timer.start(registry);
    }

    public void stopApiTimer(Timer.Sample sample, String endpoint, String method) {
        sample.stop(Timer.builder("nexacity.api.response_time")
            .tag("endpoint", endpoint)
            .tag("method",   method)
            .register(registry));
    }
}
