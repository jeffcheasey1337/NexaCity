package com.nexacity.server.security.token;

import com.nexacity.server.entity.User;
import com.nexacity.server.repository.UserRepository;
import com.nexacity.server.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.util.Optional;

/**
 * RefreshTokenService — rotation + обнаружение кражи токена.
 *
 * Алгоритм:
 *  1. Клиент шлёт refresh токен → /auth/refresh
 *  2. Проверяем что токен НЕ в blacklist (если в blacklist = кража!)
 *  3. Добавляем старый токен в blacklist с TTL = оставшееся время жизни
 *  4. Генерируем новую пару access + refresh
 *  5. Возвращаем новые токены
 *
 * Обнаружение кражи:
 *  Если украденный токен использован повторно после rotation —
 *  он уже в blacklist → КРАЖА ОБНАРУЖЕНА → инвалидировать ВСЕ
 *  токены пользователя (добавить userId в global blacklist).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private static final String BLACKLIST_PREFIX = "refresh_blacklist:";
    private static final String USER_REVOKED_PREFIX = "user_revoked:";

    private final RedisTemplate<String, String> redis;
    private final JwtService    jwtService;
    private final UserRepository userRepo;

    /**
     * Выполнить rotation refresh токена.
     * @return новая пара {accessToken, refreshToken} или пустой Optional при ошибке
     */
    public Optional<TokenPair> rotate(String refreshToken) {
        // 1. Проверить валидность токена (подпись + срок)
        if (!jwtService.isValid(refreshToken)) {
            log.warn("Invalid refresh token signature");
            return Optional.empty();
        }

        String userId = jwtService.extractUserId(refreshToken);
        if (userId == null) return Optional.empty();

        // 2. Проверить глобальный отзыв пользователя
        if (isUserRevoked(userId)) {
            log.warn("All tokens revoked for user {}", userId);
            return Optional.empty();
        }

        // 3. Проверить blacklist
        if (isBlacklisted(refreshToken)) {
            // КРАЖА ОБНАРУЖЕНА — этот токен уже был использован!
            log.error("THEFT DETECTED: refresh token reuse for userId={}", userId);
            // Инвалидировать ВСЕ токены пользователя
            revokeAllUserTokens(userId);
            return Optional.empty();
        }

        // 4. Загрузить пользователя
        Optional<User> userOpt = userRepo.findById(Long.parseLong(userId));
        if (userOpt.isEmpty() || userOpt.get().isBanned()) return Optional.empty();
        User user = userOpt.get();

        // 5. Добавить старый refresh в blacklist
        //    TTL = время до истечения (чтобы не хранить вечно)
        long remainingTtlMs = jwtService.getRemainingTtlMs(refreshToken);
        if (remainingTtlMs > 0) {
            addToBlacklist(refreshToken, remainingTtlMs);
        }

        // 6. Генерировать новую пару токенов
        String newAccess  = jwtService.generateAccess(user);
        String newRefresh = jwtService.generateRefresh(user);

        log.info("Token rotated for userId={}", userId);
        return Optional.of(new TokenPair(newAccess, newRefresh));
    }

    /** Принудительный выход со всех устройств */
    public void revokeAllUserTokens(String userId) {
        // Записать timestamp отзыва — все токены выданные ДО этого момента невалидны
        redis.opsForValue().set(
            USER_REVOKED_PREFIX + userId,
            String.valueOf(System.currentTimeMillis()),
            Duration.ofDays(30)
        );
        log.info("All tokens revoked for userId={}", userId);
    }

    /** Выход конкретного токена (logout) */
    public void invalidate(String refreshToken) {
        if (!jwtService.isValid(refreshToken)) return;
        long remainingMs = jwtService.getRemainingTtlMs(refreshToken);
        if (remainingMs > 0) addToBlacklist(refreshToken, remainingMs);
    }

    // ── Проверки ──────────────────────────────────────────

    private boolean isBlacklisted(String token) {
        return Boolean.TRUE.equals(redis.hasKey(BLACKLIST_PREFIX + token.hashCode()));
    }

    private boolean isUserRevoked(String userId) {
        String revokedAt = redis.opsForValue().get(USER_REVOKED_PREFIX + userId);
        if (revokedAt == null) return false;
        // Если токен выдан ДО отзыва — он невалидный
        // (проверка через issued-at в JWT — упрощённо: просто блокируем)
        return true;
    }

    private void addToBlacklist(String token, long ttlMs) {
        redis.opsForValue().set(
            BLACKLIST_PREFIX + token.hashCode(),
            "1",
            Duration.ofMillis(ttlMs)
        );
    }

    public record TokenPair(String accessToken, String refreshToken) {}
}
