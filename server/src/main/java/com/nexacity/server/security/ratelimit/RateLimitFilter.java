package com.nexacity.server.security.ratelimit;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.time.Duration;
import java.util.Map;

/**
 * RateLimitFilter — защита эндпоинтов от brute-force атак.
 *
 * Ограничения:
 *   /api/v1/auth/login         — 5  попыток / 15 мин на IP
 *   /api/v1/auth/register      — 3  попытки / 10 мин на IP
 *   /api/v1/auth/forgot-password — 3  попытки / 30 мин на IP
 *   /api/v1/** (прочие)        — 200 запросов / мин на IP (общий rate limit)
 *
 * При превышении: 429 Too Many Requests + Retry-After заголовок.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RateLimitFilter extends OncePerRequestFilter {

    private final RedisTemplate<String, String> redis;

    // Конфиг ограничений
    private static final Map<String, RateLimit> LIMITS = Map.of(
        "/api/v1/auth/login",          new RateLimit(5,   15 * 60),
        "/api/v1/auth/register",       new RateLimit(3,   10 * 60),
        "/api/v1/auth/forgot-password",new RateLimit(3,   30 * 60),
        "/api/v1/auth/reset-password", new RateLimit(3,   30 * 60)
    );

    private static final int GLOBAL_LIMIT  = 200;
    private static final int GLOBAL_WINDOW = 60; // 1 минута

    @Override
    protected void doFilterInternal(HttpServletRequest req,
                                     HttpServletResponse res,
                                     FilterChain chain)
            throws ServletException, IOException {

        String ip   = getClientIp(req);
        String path = req.getRequestURI();

        RateLimit limit = LIMITS.get(path);

        if (limit != null) {
            // Специфичный лимит для чувствительного эндпоинта
            if (!checkLimit(ip, path, limit.maxRequests, limit.windowSeconds)) {
                sendTooManyRequests(res, limit.windowSeconds);
                return;
            }
        } else if (path.startsWith("/api/v1/")) {
            // Глобальный лимит
            if (!checkLimit(ip, "global", GLOBAL_LIMIT, GLOBAL_WINDOW)) {
                sendTooManyRequests(res, GLOBAL_WINDOW);
                return;
            }
        }

        chain.doFilter(req, res);
    }

    private boolean checkLimit(String ip, String endpoint,
                                 int maxRequests, int windowSeconds) {
        String key = "rate_limit:" + endpoint + ":" + ip;
        try {
            Long count = redis.opsForValue().increment(key);
            if (count == null) return true;

            // Установить TTL только для первого запроса
            if (count == 1) {
                redis.expire(key, Duration.ofSeconds(windowSeconds));
            }

            if (count > maxRequests) {
                log.warn("Rate limit exceeded: ip={} endpoint={} count={}", ip, endpoint, count);
                return false;
            }
            return true;

        } catch (Exception e) {
            // Redis недоступен — пропускаем (fail open)
            log.error("Redis rate limit error: {}", e.getMessage());
            return true;
        }
    }

    private void sendTooManyRequests(HttpServletResponse res, int retryAfter)
            throws IOException {
        res.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        res.setContentType(MediaType.APPLICATION_JSON_VALUE);
        res.setHeader("Retry-After", String.valueOf(retryAfter));
        res.getWriter().write("""
            {"success":false,"message":"Слишком много запросов. Попробуй через %d секунд."}
            """.formatted(retryAfter));
    }

    private String getClientIp(HttpServletRequest req) {
        // Поддержка X-Forwarded-For (за Nginx/proxy)
        String xff = req.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isEmpty() && !"unknown".equalsIgnoreCase(xff)) {
            return xff.split(",")[0].trim();
        }
        String xri = req.getHeader("X-Real-IP");
        if (xri != null && !xri.isEmpty()) return xri;
        return req.getRemoteAddr();
    }

    private record RateLimit(int maxRequests, int windowSeconds) {}
}
