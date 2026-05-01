package com.nexacity.server.scheduled;

import com.nexacity.server.repository.*;
import com.nexacity.server.service.email.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Component
@EnableScheduling
@RequiredArgsConstructor
public class ScheduledTasks {

    private final OrderRepository     orderRepo;
    private final UserRepository      userRepo;
    private final UserCourseRepository userCourseRepo;
    private final PromoCodeRepository promoRepo;
    private final NotificationRepository notifRepo;
    private final EmailService         emailService;
    private final RedisTemplate<String, String> redis;

    // ════════════════════════════════════════════════════
    // 1. Очистка Redis токенов — каждый час
    // ════════════════════════════════════════════════════
    @Scheduled(cron = "0 0 * * * *")
    public void cleanExpiredTokens() {
        log.info("[Scheduler] Очистка просроченных токенов");
        try {
            // Удалить просроченные blacklist записи
            Set<String> blacklistKeys = redis.keys("refresh_blacklist:*");
            if (blacklistKeys != null) {
                long deleted = 0;
                for (String key : blacklistKeys) {
                    // Redis сам удаляет по TTL, просто считаем
                    if (Boolean.FALSE.equals(redis.hasKey(key))) deleted++;
                }
                log.info("[Scheduler] Blacklist: {} записей активно", blacklistKeys.size());
            }

            // Удалить просроченные rate limit счётчики
            Set<String> rateLimitKeys = redis.keys("rate_limit:*");
            if (rateLimitKeys != null) {
                log.info("[Scheduler] Rate limit: {} активных IP", rateLimitKeys.size());
            }

            // Удалить просроченные password reset токены
            Set<String> resetKeys = redis.keys("pwd_reset:*");
            if (resetKeys != null && !resetKeys.isEmpty()) {
                log.info("[Scheduler] Password reset: {} ожидают", resetKeys.size());
            }
        } catch (Exception e) {
            log.error("[Scheduler] Ошибка очистки токенов: {}", e.getMessage());
        }
    }

    // ════════════════════════════════════════════════════
    // 2. Автоотмена неоплаченных заказов через 30 мин
    // ════════════════════════════════════════════════════
    @Scheduled(cron = "0 */5 * * * *")  // каждые 5 минут проверяем
    @Transactional
    public void cancelUnpaidOrders() {
        LocalDateTime threshold = LocalDateTime.now().minusMinutes(30);
        List<Long> cancelled = orderRepo.cancelOldPendingOrders(threshold);

        if (!cancelled.isEmpty()) {
            log.info("[Scheduler] Отменено {} неоплаченных заказов", cancelled.size());
            // Вернуть товары на склад
            orderRepo.restoreStockForCancelledOrders(cancelled);
            // Уведомить пользователей
            orderRepo.findAllById(cancelled).forEach(order -> {
                try {
                    emailService.sendOrderCancelled(order.getUser(), order);
                } catch (Exception e) {
                    log.warn("[Scheduler] Не удалось отправить email: {}", e.getMessage());
                }
            });
        }
    }

    // ════════════════════════════════════════════════════
    // 3. Начисление streak XP — каждую полночь
    // ════════════════════════════════════════════════════
    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void awardStreakXP() {
        log.info("[Scheduler] Начисление streak XP");
        LocalDateTime yesterday = LocalDateTime.now().minusDays(1);

        // Найти пользователей, которые были активны вчера
        List<Long> activeUserIds = userCourseRepo.findUsersActiveAfter(yesterday);
        if (activeUserIds.isEmpty()) return;

        int xpPerStreak = 25;
        userRepo.addXpToUsers(activeUserIds, xpPerStreak);
        // Level up если порог превышен
        userRepo.levelUpUsers(activeUserIds);

        log.info("[Scheduler] Streak XP (+{}) начислен {} пользователям",
            xpPerStreak, activeUserIds.size());
    }

    // ════════════════════════════════════════════════════
    // 4. Промо-рассылка — каждый понедельник в 10:00
    // ════════════════════════════════════════════════════
    @Scheduled(cron = "0 0 10 * * MON")
    public void sendWeeklyPromo() {
        log.info("[Scheduler] Промо-рассылка понедельник");
        try {
            // Найти активные промокоды этой недели
            List<com.nexacity.server.entity.PromoCode> activePromos =
                promoRepo.findActivePromoCodesForWeeklyEmail();
            if (activePromos.isEmpty()) {
                log.info("[Scheduler] Нет активных промокодов для рассылки");
                return;
            }

            // Найти пользователей, которые разрешили promo-уведомления
            // (пакетная отправка по 100 пользователей)
            int page = 0, batchSize = 100, total = 0;
            List<com.nexacity.server.entity.User> batch;
            do {
                batch = userRepo.findUsersWithPromoNotifications(
                    org.springframework.data.domain.PageRequest.of(page++, batchSize));
                for (com.nexacity.server.entity.User user : batch) {
                    emailService.sendWeeklyPromo(user, activePromos);
                    total++;
                }
            } while (batch.size() == batchSize);

            log.info("[Scheduler] Промо-рассылка отправлена {} пользователям", total);
        } catch (Exception e) {
            log.error("[Scheduler] Ошибка промо-рассылки: {}", e.getMessage());
        }
    }

    // ════════════════════════════════════════════════════
    // 5. Удаление старых уведомлений — каждую ночь в 3:00
    // ════════════════════════════════════════════════════
    @Scheduled(cron = "0 0 3 * * *")
    @Transactional
    public void cleanOldNotifications() {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(30);
        int deleted = notifRepo.deleteReadNotificationsOlderThan(cutoff);
        if (deleted > 0)
            log.info("[Scheduler] Удалено {} старых уведомлений", deleted);
    }

    // ════════════════════════════════════════════════════
    // 6. Деактивация просроченных промокодов — ежедневно
    // ════════════════════════════════════════════════════
    @Scheduled(cron = "0 5 0 * * *")
    @Transactional
    public void deactivateExpiredPromoCodes() {
        int deactivated = promoRepo.deactivateExpired(LocalDateTime.now());
        if (deactivated > 0)
            log.info("[Scheduler] Деактивировано {} просроченных промокодов", deactivated);
    }

    // ════════════════════════════════════════════════════
    // 7. Пересчёт рейтинга товаров — каждые 6 часов
    // ════════════════════════════════════════════════════
    @Scheduled(cron = "0 0 */6 * * *")
    @Transactional
    public void recalculateProductRatings() {
        log.info("[Scheduler] Пересчёт рейтингов товаров");
        orderRepo.recalculateProductRatings();
        log.info("[Scheduler] Рейтинги обновлены");
    }
}
