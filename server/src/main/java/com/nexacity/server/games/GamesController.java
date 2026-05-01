// ════════════════════════════════════════════════════════
// GamesController.java — Spring Boot бэкенд для мини-игр
// ════════════════════════════════════════════════════════
package com.nexacity.server.games;

import com.nexacity.server.dto.response.ApiResponse;
import com.nexacity.server.entity.User;
import com.nexacity.server.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Tag(name = "Мини-игры")
@RestController
@RequestMapping("/api/v1/games")
@RequiredArgsConstructor
public class GamesController {

    private final GameScoreRepository scoreRepo;
    private final UserRepository      userRepo;

    // ── Отправить результат игры ──────────────────────────
    @Operation(summary = "Отправить результат игры и получить NexaCoins")
    @PostMapping("/score")
    public ResponseEntity<ApiResponse<ScoreResult>> submitScore(
            @RequestBody ScoreRequest req,
            Authentication auth) {

        long userId = Long.parseLong(auth.getName());
        User user   = userRepo.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));

        // Anti-cheat: проверить разумность результата
        if (!isScorePlausible(req.gameType, req.score)) {
            log.warn("Подозрительный результат: userId={} game={} score={}",
                userId, req.gameType, req.score);
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Недопустимый результат"));
        }

        // Cooldown — не больше одной попытки в 3 минуты
        boolean hasCooldown = scoreRepo.existsByUserIdAndGameTypeAndCreatedAtAfter(
            userId, req.gameType,
            LocalDateTime.now().minusMinutes(3));
        if (hasCooldown) {
            return ResponseEntity.ok(ApiResponse.error("Подожди 3 минуты до следующей игры"));
        }

        // Сохранить результат
        GameScore score = new GameScore();
        score.setUserId(userId);
        score.setGameType(req.gameType);
        score.setScore(req.score);
        score.setCoinsEarned(req.coinsEarned);
        score.setCreatedAt(LocalDateTime.now());
        scoreRepo.save(score);

        // Начислить монеты
        int prevCoins = user.getNexaCoins();
        user.setNexaCoins(prevCoins + req.coinsEarned);
        userRepo.save(user);

        // Проверить новый рекорд
        int prevRecord = scoreRepo.getPersonalBest(userId, req.gameType);
        boolean isNewRecord = req.score > prevRecord;

        // Рейтинг пользователя
        int rank = scoreRepo.getRankForGame(req.gameType, req.score);

        log.info("Игра {}: userId={} score={} coins=+{} record={}",
            req.gameType, userId, req.score, req.coinsEarned, isNewRecord);

        return ResponseEntity.ok(ApiResponse.ok(ScoreResult.builder()
            .isNewRecord(isNewRecord)
            .coinsEarned(req.coinsEarned)
            .totalCoins(user.getNexaCoins())
            .rank(rank)
            .build()));
    }

    // ── Лидерборд ────────────────────────────────────────
    @Operation(summary = "Таблица лидеров по всем играм")
    @GetMapping("/leaderboard")
    public ResponseEntity<ApiResponse<List<LeaderboardEntry>>> getLeaderboard(
            @RequestParam(defaultValue = "ALL") String gameType,
            @RequestParam(defaultValue = "10")  int    limit) {

        List<Object[]> rows = "ALL".equals(gameType)
            ? scoreRepo.getGlobalLeaderboard(PageRequest.of(0, limit))
            : scoreRepo.getGameLeaderboard(gameType, PageRequest.of(0, limit));

        List<LeaderboardEntry> entries = new ArrayList<>();
        for (Object[] row : rows) {
            LeaderboardEntry e = new LeaderboardEntry();
            e.userId     = ((Number) row[0]).longValue();
            e.userName   = (String)  row[1];
            e.avatarUrl  = (String)  row[2];
            e.totalCoins = ((Number) row[3]).intValue();
            e.rank       = entries.size() + 1;
            entries.add(e);
        }
        return ResponseEntity.ok(ApiResponse.ok(entries));
    }

    // ── Личные рекорды ───────────────────────────────────
    @Operation(summary = "Личные рекорды пользователя")
    @GetMapping("/records")
    public ResponseEntity<ApiResponse<Map<String, Integer>>> getRecords(Authentication auth) {
        long userId = Long.parseLong(auth.getName());
        Map<String, Integer> records = new LinkedHashMap<>();
        for (String game : List.of("STACK", "RUNNER", "MATCH", "QUIZ")) {
            records.put(game, scoreRepo.getPersonalBest(userId, game));
        }
        return ResponseEntity.ok(ApiResponse.ok(records));
    }

    // ── Anti-cheat ────────────────────────────────────────
    private boolean isScorePlausible(String gameType, int score) {
        return switch (gameType) {
            case "STACK"  -> score >= 0 && score <= 200;    // макс 200 уровней за сессию
            case "RUNNER" -> score >= 0 && score <= 30000;  // макс 30км
            case "MATCH"  -> score >= 0 && score <= 50000;  // макс 50000 очков за 60 сек
            case "QUIZ"   -> score >= 0 && score <= 1000;   // 10 вопросов × 100 очков
            default       -> score >= 0 && score <= 100000;
        };
    }
}

// DTOs
@Data class ScoreRequest  { String gameType; int score, coinsEarned; }
@Data @Builder class ScoreResult { boolean isNewRecord; int coinsEarned, totalCoins, rank; }
@Data class LeaderboardEntry { long userId; String userName, avatarUrl; int totalCoins, rank; }

// ════════════════════════════════════════════════════════
// SmartHomeController.java — проксирует команды на устройства
// (опционально — если хочешь управление из веба/Алисы тоже)
// ════════════════════════════════════════════════════════
package com.nexacity.server.smarthome;

import com.nexacity.server.dto.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

/**
 * SmartHomeController — сервер как прокси для умного дома.
 *
 * Зачем нужен серверный прокси:
 *   1. Выполнение автоматизаций при событиях (заказ принят → свет включить)
 *   2. Логирование команд для отладки
 *   3. Управление через Яндекс Алису (webhook → сервер → устройство)
 *   4. Расписание (включить свет в 7:00 через @Scheduled)
 *
 * Прямое управление (устройство в локальной сети):
 *   Используй SmartHomeManager на Android — без сервера, быстрее
 */
@Slf4j
@Tag(name = "Умный дом")
@RestController
@RequestMapping("/api/v1/smarthome")
@RequiredArgsConstructor
public class SmartHomeController {

    private final SmartHomeService service;

    @Operation(summary = "Выполнить команду устройству",
               description = "Команды: ON, OFF, BRIGHTNESS:{value}, TEMPERATURE:{value}, LOCK:{locked}")
    @PostMapping("/devices/{deviceId}/command")
    public ResponseEntity<ApiResponse<Boolean>> executeCommand(
            @PathVariable String deviceId,
            @RequestBody  SmartCommandRequest req,
            Authentication auth) {

        long userId = Long.parseLong(auth.getName());
        boolean result = service.executeForUser(userId, deviceId, req);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @Operation(summary = "Выполнить сценарий",
               description = "Сценарии: GOOD_MORNING, LEAVING, NIGHT, MOVIE")
    @PostMapping("/scenarios/{scenarioId}")
    public ResponseEntity<ApiResponse<Void>> runScenario(
            @PathVariable String scenarioId,
            Authentication auth) {

        long userId = Long.parseLong(auth.getName());
        service.runScenario(userId, scenarioId);
        log.info("Сценарий {} запущен userId={}", scenarioId, userId);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @Operation(summary = "Автоматизация при событии заказа")
    @PostMapping("/automation/order/{orderId}")
    public ResponseEntity<ApiResponse<Void>> orderAutomation(
            @PathVariable long orderId,
            @RequestParam String event, // ORDERED / ON_THE_WAY / DELIVERED
            Authentication auth) {

        long userId = Long.parseLong(auth.getName());
        service.triggerOrderAutomation(userId, orderId, event);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }
}

@Data class SmartCommandRequest { String commandType; Map<String, Object> params; }
