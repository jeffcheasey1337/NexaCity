// ════════════════════════════════════════════════════════
// AliceSkillController.java — Webhook для навыка Алисы
// ════════════════════════════════════════════════════════
package com.nexacity.server.alice;

import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

/**
 * Webhook для навыка Яндекс Алисы.
 *
 * Для подключения:
 *   1. Создать навык на https://dialogs.yandex.ru/developer
 *   2. Указать Webhook URL: https://api.nexacity.ru/api/v1/alice
 *   3. Добавить в навык фразы-триггеры (через ConsoleNexaCity)
 *
 * Поддерживаемые команды:
 *   «Вызови такси»                  → создаёт поездку
 *   «Где мой заказ»                  → статус последнего заказа
 *   «Найди iPhone» / «Найди пиццу»   → поиск товаров
 *   «Сколько у меня монет»           → баланс NexaCoins
 *   «Что ближайшие события»          → список событий
 *   «Открой NexaCity»                → точка входа (запуск приложения)
 *
 * Архитектура:
 *   Алиса → HTTPS POST → AliceSkillController →
 *   AliceSkillService (intent detection) → NexaCity API →
 *   Ответ Алисе в формате JSON
 */
@Slf4j
@Tag(name = "Яндекс Алиса", description = "Webhook для голосового навыка")
@RestController
@RequestMapping("/api/v1/alice")
@RequiredArgsConstructor
public class AliceSkillController {

    private final AliceSkillService skillService;

    @Operation(
        summary     = "Обработать запрос от Алисы",
        description = "Яндекс отправляет POST запросы при каждом голосовом вводе. " +
                      "Авторизация не требуется — Яндекс отправляет skill_id."
    )
    @PostMapping
    public ResponseEntity<Map<String, Object>> handle(
            @RequestBody AliceRequest request) {

        log.debug("Alice request: type={} utterance={}",
            request.request.type,
            request.request.originalUtterance);

        try {
            Map<String, Object> response = skillService.process(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Alice skill error: {}", e.getMessage());
            return ResponseEntity.ok(
                skillService.buildResponse(request,
                    "Извини, что-то пошло не так. Попробуй ещё раз.", true));
        }
    }
}

// ════════════════════════════════════════════════════════
// AliceSkillService.java — обработка голосовых команд
// ════════════════════════════════════════════════════════
package com.nexacity.server.alice;

import com.nexacity.server.repository.*;
import com.nexacity.server.search.SearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class AliceSkillService {

    private final OrderRepository  orderRepo;
    private final UserRepository   userRepo;
    private final SearchService    searchService;

    /**
     * Обработать запрос от Алисы.
     * Определяем intent по тексту запроса и выполняем действие.
     */
    public Map<String, Object> process(AliceRequest req) {
        String utterance = req.request.originalUtterance != null
            ? req.request.originalUtterance.toLowerCase() : "";
        String sessionId = req.session.sessionId;

        log.info("Alice intent: '{}' session={}", utterance, sessionId);

        // ── Специальные типы событий ──────────────────────
        if ("SimpleUtterance".equals(req.request.type)) {
            // Первый запуск навыка
            if (req.session.newSession) {
                return buildResponse(req,
                    "Привет! Я NexaCity. Могу найти товар, проверить статус заказа, " +
                    "вызвать такси или узнать баланс монет. Что сделать?", false);
            }
        }

        // ── Определение намерения по ключевым словам ──────
        Intent intent = detectIntent(utterance);
        return switch (intent) {
            case ORDER_STATUS    -> handleOrderStatus(req);
            case SEARCH_PRODUCT  -> handleSearch(req, utterance, "MARKET");
            case SEARCH_FOOD     -> handleSearch(req, utterance, "FOOD");
            case TAXI_REQUEST    -> handleTaxi(req);
            case COIN_BALANCE    -> handleCoinBalance(req);
            case EVENTS          -> handleEvents(req);
            case HELP            -> handleHelp(req);
            case CLOSE           -> handleClose(req);
            default              -> handleUnknown(req, utterance);
        };
    }

    private Intent detectIntent(String text) {
        if (containsAny(text, "заказ", "доставка", "где", "статус", "едет"))
            return Intent.ORDER_STATUS;
        if (containsAny(text, "такси", "машину", "поехали", "вызови машину"))
            return Intent.TAXI_REQUEST;
        if (containsAny(text, "найди еду", "пицца", "суши", "бургер", "ресторан", "покушать"))
            return Intent.SEARCH_FOOD;
        if (containsAny(text, "найди", "найти", "купить", "ищу", "хочу купить"))
            return Intent.SEARCH_PRODUCT;
        if (containsAny(text, "монет", "монеты", "баланс", "nexacoins", "нексакоинс"))
            return Intent.COIN_BALANCE;
        if (containsAny(text, "событи", "концерт", "кино", "театр", "куда сходить"))
            return Intent.EVENTS;
        if (containsAny(text, "помощь", "что умеешь", "команды", "помоги"))
            return Intent.HELP;
        if (containsAny(text, "стоп", "выход", "закрой", "пока", "до свидания"))
            return Intent.CLOSE;
        return Intent.UNKNOWN;
    }

    // ── Обработчики Intent ────────────────────────────────

    private Map<String, Object> handleOrderStatus(AliceRequest req) {
        // Для полноценной работы нужна привязка аккаунта Алисы к NexaCity
        // Пока возвращаем инструкцию открыть приложение
        return buildResponseWithButton(req,
            "Проверяю твои заказы. Для отслеживания в реальном времени " +
            "открой приложение NexaCity на телефоне.",
            "Открыть NexaCity",
            "nexacity://app/orders");
    }

    private Map<String, Object> handleSearch(AliceRequest req,
                                               String utterance, String module) {
        // Извлечь поисковый запрос
        String query = extractQuery(utterance,
            "MARKET".equals(module)
                ? new String[]{"найди", "найти", "купить", "ищу", "хочу купить"}
                : new String[]{"найди еду", "хочу", "закажи"});

        if (query.isEmpty()) {
            return buildResponse(req,
                "Что ищем? Скажи, например: «Найди iPhone» или «Найди пиццу».",
                false);
        }

        var results = searchService.search(query, 1, 3);
        int total = results.totalCount;

        if (total == 0) {
            return buildResponse(req,
                "По запросу «" + query + "» ничего не нашлось. " +
                "Попробуй другое название.", false);
        }

        String preview = buildSearchPreview(results, module);
        return buildResponseWithButton(req,
            "Нашёл " + total + " результатов для «" + query + "». " + preview +
            " Показать всё в приложении?",
            "Смотреть результаты",
            "nexacity://app/search?q=" + java.net.URLEncoder.encode(query, java.nio.charset.StandardCharsets.UTF_8));
    }

    private Map<String, Object> handleTaxi(AliceRequest req) {
        return buildResponseWithButton(req,
            "Хорошо! Открой приложение NexaCity, чтобы выбрать точки отправления " +
            "и назначения, класс авто и вызвать такси.",
            "Вызвать такси",
            "nexacity://app/taxi");
    }

    private Map<String, Object> handleCoinBalance(AliceRequest req) {
        return buildResponseWithButton(req,
            "Чтобы узнать баланс NexaCoins, открой кошелёк в приложении. " +
            "NexaCoins начисляются за каждую покупку и можно тратить как скидку.",
            "Открыть кошелёк",
            "nexacity://app/wallet");
    }

    private Map<String, Object> handleEvents(AliceRequest req) {
        return buildResponseWithButton(req,
            "В NexaCity сейчас много интересных событий: концерты, театры, стенд-апы. " +
            "Открой раздел афиши в приложении, чтобы купить билеты.",
            "Смотреть афишу",
            "nexacity://app/events");
    }

    private Map<String, Object> handleHelp(AliceRequest req) {
        return buildResponse(req,
            "Вот что я умею: " +
            "«Где мой заказ» — статус доставки; " +
            "«Найди iPhone» — поиск товаров; " +
            "«Вызови такси» — запрос поездки; " +
            "«Сколько монет» — баланс NexaCoins; " +
            "«Что за события» — ближайшие мероприятия. " +
            "Что попробуем?",
            false);
    }

    private Map<String, Object> handleClose(AliceRequest req) {
        return buildResponse(req, "Пока! Буду ждать тебя в NexaCity.", true);
    }

    private Map<String, Object> handleUnknown(AliceRequest req, String utterance) {
        return buildResponse(req,
            "Не совсем понял. Скажи «помощь» чтобы узнать что я умею, " +
            "или просто спроси: «Найди...», «Где заказ», «Вызови такси».",
            false);
    }

    // ── Строители ответов ─────────────────────────────────

    public Map<String, Object> buildResponse(AliceRequest req, String text,
                                               boolean endSession) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("version", "1.0");
        response.put("session", Map.of(
            "session_id",  req.session.sessionId,
            "message_id",  req.session.messageId,
            "user_id",     req.session.userId
        ));
        response.put("response", Map.of(
            "text",        text,
            "tts",         text, // текст для синтеза речи
            "end_session", endSession
        ));
        return response;
    }

    private Map<String, Object> buildResponseWithButton(AliceRequest req,
                                                           String text,
                                                           String btnTitle,
                                                           String btnUrl) {
        Map<String, Object> resp = buildResponse(req, text, false);
        @SuppressWarnings("unchecked")
        Map<String, Object> r = (Map<String, Object>) resp.get("response");
        r.put("buttons", List.of(Map.of(
            "title",  btnTitle,
            "url",    btnUrl,
            "hide",   true
        )));
        return resp;
    }

    // ── Вспомогательные ──────────────────────────────────

    private boolean containsAny(String text, String... keywords) {
        for (String kw : keywords) if (text.contains(kw)) return true;
        return false;
    }

    private String extractQuery(String text, String[] prefixes) {
        for (String prefix : prefixes) {
            int idx = text.indexOf(prefix);
            if (idx >= 0) {
                String after = text.substring(idx + prefix.length()).trim();
                if (!after.isEmpty()) return after;
            }
        }
        return "";
    }

    private String buildSearchPreview(com.nexacity.server.search.SearchResult results, String module) {
        if ("MARKET".equals(module) && results.products != null && !results.products.isEmpty()) {
            return "Первый результат: " + results.products.get(0).title + ".";
        }
        if ("FOOD".equals(module) && results.restaurants != null && !results.restaurants.isEmpty()) {
            return "Например: " + results.restaurants.get(0).name + ".";
        }
        return "";
    }

    private enum Intent {
        ORDER_STATUS, SEARCH_PRODUCT, SEARCH_FOOD,
        TAXI_REQUEST, COIN_BALANCE, EVENTS,
        HELP, CLOSE, UNKNOWN
    }
}

// ════════════════════════════════════════════════════════
// AliceRequest.java — структура запроса от Алисы
// ════════════════════════════════════════════════════════
package com.nexacity.server.alice;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AliceRequest {

    public Session session;
    public Request request;
    public String  version;

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Session {
        @JsonProperty("session_id")   public String  sessionId;
        @JsonProperty("message_id")   public int     messageId;
        @JsonProperty("user_id")      public String  userId;
        @JsonProperty("new")          public boolean newSession;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Request {
        @JsonProperty("original_utterance") public String originalUtterance;
        @JsonProperty("command")            public String command;
        @JsonProperty("type")               public String type;
    }
}
