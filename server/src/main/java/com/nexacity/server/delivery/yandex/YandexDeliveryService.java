package com.nexacity.server.delivery.yandex;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.*;

/**
 * YandexDeliveryService — интеграция с Яндекс Доставкой.
 *
 * API: https://courier.yandex.ru/api/b2b/platform
 *
 * Для подключения:
 *   1. Зарегистрировать в Яндекс Доставке: https://courier.yandex.ru
 *   2. Добавить в application.yml:
 *      yandex.delivery.token: YOUR_TOKEN
 *      yandex.delivery.base-url: https://b2b.taxi.yandex.net/b2b/cargo/integration/v2
 *
 * Возможности:
 *   - Расчёт стоимости доставки между двумя точками
 *   - Создание заявки на доставку
 *   - Отслеживание статуса в реальном времени
 *   - Получение координат курьера
 *
 * Рекомендация использования:
 *   При нехватке своих курьеров — автоматически переключаться
 *   на Яндекс Доставку. Сравниваем стоимость своей доставки
 *   и Яндекса, предлагаем пользователю выгодный вариант.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class YandexDeliveryService {

    @Value("${yandex.delivery.token:}")
    private String apiToken;

    @Value("${yandex.delivery.base-url:https://b2b.taxi.yandex.net/b2b/cargo/integration/v2}")
    private String baseUrl;

    private final RestTemplate   restTemplate = new RestTemplate();
    private final ObjectMapper   mapper       = new ObjectMapper();

    // ── Расчёт стоимости доставки ─────────────────────────
    public DeliveryEstimate estimate(DeliveryPoint from, DeliveryPoint to) {
        if (apiToken.isBlank()) {
            log.warn("Yandex Delivery token not configured, using mock");
            return mockEstimate(from, to);
        }

        try {
            Map<String, Object> body = Map.of(
                "route_points", List.of(
                    Map.of(
                        "coordinates", Map.of("lat", from.lat, "lon", from.lng),
                        "type", "source",
                        "visit_order", 1
                    ),
                    Map.of(
                        "coordinates", Map.of("lat", to.lat, "lon", to.lng),
                        "type", "destination",
                        "visit_order", 2
                    )
                ),
                "requirements", Map.of(
                    "cargo_loaders", 0,
                    "auto_accept",   true
                )
            );

            HttpHeaders headers = buildHeaders();
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(
                baseUrl + "/check-price", request, Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                @SuppressWarnings("unchecked")
                Map<String, Object> data = (Map<String, Object>) response.getBody();
                Double price = extractPrice(data);
                return DeliveryEstimate.builder()
                    .provider("YANDEX")
                    .priceRub(price)
                    .eta(estimateEta(from, to))
                    .currency("RUB")
                    .available(true)
                    .build();
            }
        } catch (Exception e) {
            log.error("Yandex Delivery estimate failed: {}", e.getMessage());
        }
        return DeliveryEstimate.unavailable("YANDEX");
    }

    // ── Создать заявку на доставку ─────────────────────────
    public String createDelivery(CreateDeliveryRequest req) {
        if (apiToken.isBlank()) return "MOCK_" + System.currentTimeMillis();

        try {
            Map<String, Object> body = buildDeliveryBody(req);
            HttpHeaders headers = buildHeaders();
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(
                baseUrl + "/claims/create?request_id=" + req.orderId,
                request, Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                String claimId = (String) response.getBody().get("id");
                log.info("Yandex Delivery claim created: claimId={} orderId={}",
                    claimId, req.orderId);
                return claimId;
            }
        } catch (Exception e) {
            log.error("Yandex Delivery create failed: {}", e.getMessage());
        }
        return null;
    }

    // ── Статус доставки ───────────────────────────────────
    public DeliveryStatus getStatus(String claimId) {
        if (apiToken.isBlank() || claimId.startsWith("MOCK_"))
            return DeliveryStatus.builder().status("accepted").build();

        try {
            HttpHeaders headers = buildHeaders();
            ResponseEntity<Map> response = restTemplate.exchange(
                baseUrl + "/claims/info?claim_id=" + claimId,
                HttpMethod.GET, new HttpEntity<>(headers), Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return DeliveryStatus.builder()
                    .status((String) response.getBody().get("status"))
                    .claimId(claimId)
                    .build();
            }
        } catch (Exception e) {
            log.error("Yandex Delivery status failed: {}", e.getMessage());
        }
        return DeliveryStatus.builder().status("unknown").build();
    }

    // ── Получить координаты курьера ───────────────────────
    public CourierLocation getCourierLocation(String claimId) {
        if (apiToken.isBlank()) return null;

        try {
            HttpHeaders headers = buildHeaders();
            ResponseEntity<Map> response = restTemplate.exchange(
                baseUrl + "/claims/courier-position?claim_id=" + claimId,
                HttpMethod.GET, new HttpEntity<>(headers), Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                @SuppressWarnings("unchecked")
                Map<String, Object> point = (Map<String, Object>)
                    response.getBody().get("position");
                if (point != null) {
                    return CourierLocation.builder()
                        .lat(((Number) point.get("lat")).doubleValue())
                        .lng(((Number) point.get("lon")).doubleValue())
                        .build();
                }
            }
        } catch (Exception e) {
            log.debug("Yandex courier location: {}", e.getMessage());
        }
        return null;
    }

    // ── Сравнение своего курьера и Яндекса ────────────────
    /**
     * Возвращает более выгодный вариант доставки.
     * @param ownDeliveryPrice стоимость доставки своим курьером
     */
    public DeliveryComparison compare(DeliveryPoint from, DeliveryPoint to,
                                        double ownDeliveryPrice, int ownEtaMin) {
        DeliveryEstimate yandex = estimate(from, to);

        return DeliveryComparison.builder()
            .own(DeliveryOption.builder()
                .provider("OWN")
                .label("Доставка NexaCity")
                .priceRub(ownDeliveryPrice)
                .etaMinutes(ownEtaMin)
                .recommended(ownDeliveryPrice <= (yandex.priceRub != null ? yandex.priceRub : Double.MAX_VALUE))
                .build())
            .yandex(DeliveryOption.builder()
                .provider("YANDEX")
                .label("Яндекс Доставка")
                .priceRub(yandex.priceRub)
                .etaMinutes(yandex.eta)
                .available(yandex.available)
                .recommended(yandex.available && yandex.priceRub != null
                    && yandex.priceRub < ownDeliveryPrice)
                .build())
            .build();
    }

    // ── Вспомогательные ───────────────────────────────────
    private HttpHeaders buildHeaders() {
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.APPLICATION_JSON);
        h.set("Authorization", "Bearer " + apiToken);
        return h;
    }

    private Double extractPrice(Map<String, Object> data) {
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> price = (Map<String, Object>) data.get("price");
            if (price != null) return ((Number) price.get("amount")).doubleValue();
        } catch (Exception ignored) {}
        return null;
    }

    private int estimateEta(DeliveryPoint from, DeliveryPoint to) {
        double dist = Math.sqrt(
            Math.pow(from.lat - to.lat, 2) + Math.pow(from.lng - to.lng, 2));
        return (int)(dist * 111 * 2.5) + 15; // примерно
    }

    private Map<String, Object> buildDeliveryBody(CreateDeliveryRequest req) {
        return Map.of(
            "route_points", List.of(
                Map.of(
                    "address", Map.of("fullname", req.fromAddress),
                    "coordinates", Map.of("lat", req.fromLat, "lon", req.fromLng),
                    "type", "source", "visit_order", 1,
                    "contact", Map.of("name", req.senderName, "phone", req.senderPhone)
                ),
                Map.of(
                    "address", Map.of("fullname", req.toAddress),
                    "coordinates", Map.of("lat", req.toLat, "lon", req.toLng),
                    "type", "destination", "visit_order", 2,
                    "contact", Map.of("name", req.recipientName, "phone", req.recipientPhone)
                )
            ),
            "comment",      req.comment != null ? req.comment : "",
            "requirements", Map.of("cargo_loaders", 0, "auto_accept", true)
        );
    }

    private DeliveryEstimate mockEstimate(DeliveryPoint from, DeliveryPoint to) {
        return DeliveryEstimate.builder()
            .provider("YANDEX").priceRub(299.0)
            .eta(35).currency("RUB").available(true)
            .build();
    }
}

// ── DTOs ─────────────────────────────────────────────────
package com.nexacity.server.delivery.yandex;

import lombok.*;

@Data @Builder class DeliveryEstimate {
    String provider, currency;
    Double priceRub;
    int    eta;
    boolean available;
    static DeliveryEstimate unavailable(String p) {
        return DeliveryEstimate.builder().provider(p).available(false).build();
    }
}

@Data class DeliveryPoint { public double lat, lng; public String address; }

@Data class CreateDeliveryRequest {
    public long orderId;
    public double fromLat, fromLng, toLat, toLng;
    public String fromAddress, toAddress;
    public String senderName, senderPhone, recipientName, recipientPhone, comment;
}

@Data @Builder class DeliveryStatus  { String status, claimId; }
@Data @Builder class CourierLocation { double lat, lng; }
@Data @Builder class DeliveryOption  {
    String  provider, label;
    Double  priceRub;
    int     etaMinutes;
    boolean available, recommended;
}
@Data @Builder class DeliveryComparison { DeliveryOption own, yandex; }
