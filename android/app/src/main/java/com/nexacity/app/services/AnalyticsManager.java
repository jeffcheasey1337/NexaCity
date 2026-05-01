package com.nexacity.app.services;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import com.google.firebase.analytics.FirebaseAnalytics;

/**
 * AnalyticsManager — единый трекинг событий.
 * Отправляет в Firebase, Яндекс AppMetrica или оба сразу.
 *
 * Firebase Analytics:
 *   + Бесплатно и без лимитов
 *   + Интеграция с Crashlytics, Remote Config, A/B тестами
 *   + BigQuery экспорт для сложного анализа
 *   − Данные попадают на серверы Google (за пределами РФ)
 *   − Не работает на устройствах без GMS (Huawei)
 *
 * Яндекс AppMetrica:
 *   + Данные хранятся в РФ (ФЗ-152 о персональных данных)
 *   + Работает без GMS (Huawei, российские устройства)
 *   + Лучшая воронка конверсии для российского рынка
 *   + Бесплатно до 1 млрд событий/месяц
 *   − Меньше интеграций с другими сервисами
 *
 * Рекомендация: BOTH — данные идут в оба сервиса.
 * Для приложений в России — AppMetrica обязательна
 * из-за требований ФЗ-152. Firebase — для A/B тестов.
 *
 * Использование:
 *   AnalyticsManager.get(ctx).track("product_view", Map.of("product_id", "42"));
 *   AnalyticsManager.get(ctx).trackPurchase(orderId, amount, "MARKET");
 *   AnalyticsManager.get(ctx).trackScreen("ProductDetail");
 */
public class AnalyticsManager {

    private static final String TAG = "Analytics";
    private static volatile AnalyticsManager INSTANCE;

    private final Context ctx;
    private FirebaseAnalytics firebaseAnalytics;

    private AnalyticsManager(Context ctx) {
        this.ctx = ctx.getApplicationContext();
        try {
            this.firebaseAnalytics = FirebaseAnalytics.getInstance(ctx);
        } catch (Exception e) {
            Log.w(TAG, "Firebase Analytics not available");
        }
    }

    public static AnalyticsManager get(Context ctx) {
        if (INSTANCE == null) synchronized (AnalyticsManager.class) {
            if (INSTANCE == null) INSTANCE = new AnalyticsManager(ctx);
        }
        return INSTANCE;
    }

    // ── Трекинг произвольного события ─────────────────────
    public void track(String event, java.util.Map<String, Object> params) {
        String provider = ServicesProvider.getAnalytics(ctx);

        if (ServicesProvider.ANALYTICS_FIREBASE.equals(provider)
         || ServicesProvider.ANALYTICS_BOTH.equals(provider)) {
            trackFirebase(event, params);
        }
        if (ServicesProvider.ANALYTICS_APPMETRICA.equals(provider)
         || ServicesProvider.ANALYTICS_BOTH.equals(provider)) {
            trackAppMetrica(event, params);
        }
    }

    // ── Стандартные события ───────────────────────────────

    /** Просмотр экрана */
    public void trackScreen(String screenName) {
        track("screen_view", java.util.Map.of("screen_name", screenName));
        Log.d(TAG, "Screen: " + screenName);
    }

    /** Просмотр товара */
    public void trackProductView(long productId, String title, double price) {
        track("view_item", java.util.Map.of(
            "item_id",    String.valueOf(productId),
            "item_name",  title,
            "price",      price,
            "currency",   "RUB"
        ));
    }

    /** Добавление в корзину */
    public void trackAddToCart(long productId, String title, double price, int qty) {
        track("add_to_cart", java.util.Map.of(
            "item_id",   String.valueOf(productId),
            "item_name", title,
            "price",     price,
            "quantity",  qty
        ));
    }

    /** Оформление заказа */
    public void trackPurchase(long orderId, double amount, String orderType) {
        track("purchase", java.util.Map.of(
            "transaction_id", String.valueOf(orderId),
            "value",           amount,
            "currency",        "RUB",
            "order_type",      orderType
        ));
    }

    /** Вызов такси */
    public void trackTaxiRequest(String carClass, double estimatedPrice) {
        track("taxi_request", java.util.Map.of(
            "car_class", carClass,
            "price",     estimatedPrice
        ));
    }

    /** Запись на курс */
    public void trackCourseEnroll(long courseId, String title, boolean isFree) {
        track("course_enroll", java.util.Map.of(
            "course_id",   String.valueOf(courseId),
            "course_name", title,
            "is_free",     isFree
        ));
    }

    /** Регистрация */
    public void trackSignUp(String method) {
        track("sign_up", java.util.Map.of("method", method));
    }

    /** Вход */
    public void trackLogin(String method) {
        track("login", java.util.Map.of("method", method));
    }

    /** Поиск */
    public void trackSearch(String query, int resultCount) {
        track("search", java.util.Map.of(
            "search_term",   query,
            "result_count",  resultCount
        ));
    }

    /** Применение промокода */
    public void trackPromoApplied(String code, double discount) {
        track("promo_applied", java.util.Map.of(
            "promo_code", code,
            "discount",   discount
        ));
    }

    // ── Firebase ──────────────────────────────────────────
    private void trackFirebase(String event, java.util.Map<String, Object> params) {
        if (firebaseAnalytics == null) return;
        Bundle bundle = new Bundle();
        if (params != null) {
            for (java.util.Map.Entry<String, Object> e : params.entrySet()) {
                Object v = e.getValue();
                if (v instanceof String)  bundle.putString(e.getKey(), (String) v);
                else if (v instanceof Double)  bundle.putDouble(e.getKey(), (Double) v);
                else if (v instanceof Integer) bundle.putInt(e.getKey(), (Integer) v);
                else if (v instanceof Boolean) bundle.putBoolean(e.getKey(), (Boolean) v);
                else bundle.putString(e.getKey(), String.valueOf(v));
            }
        }
        firebaseAnalytics.logEvent(sanitize(event), bundle);
        Log.v(TAG, "[Firebase] " + event + " " + (params != null ? params : ""));
    }

    // ── Яндекс AppMetrica ─────────────────────────────────
    private void trackAppMetrica(String event, java.util.Map<String, Object> params) {
        try {
            Class<?> yam = Class.forName("io.appmetrica.analytics.AppMetrica");
            // io.appmetrica.analytics:analytics:6.+
            // AppMetrica.reportEvent(event, params.toString())
            yam.getMethod("reportEvent", String.class, String.class)
                .invoke(null, event, params != null ? params.toString() : "{}");
            Log.v(TAG, "[AppMetrica] " + event);
        } catch (ClassNotFoundException e) {
            Log.w(TAG, "AppMetrica SDK not found");
        } catch (Exception e) {
            Log.e(TAG, "AppMetrica error: " + e.getMessage());
        }
    }

    // ── Вспомогательные ──────────────────────────────────
    private String sanitize(String event) {
        // Firebase: только буквы, цифры и _; макс 40 символов
        return event.replaceAll("[^a-zA-Z0-9_]", "_")
            .substring(0, Math.min(event.length(), 40));
    }

    /** Установить user_id (после логина) */
    public void setUserId(String userId) {
        if (firebaseAnalytics != null) firebaseAnalytics.setUserId(userId);
    }
}
