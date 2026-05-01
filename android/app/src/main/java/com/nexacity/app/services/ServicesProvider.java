// ════════════════════════════════════════════════════════
// ServicesProvider.java
// Единая точка настройки всех внешних сервисов.
// Каждый провайдер сохраняется отдельным ключом в SharedPreferences.
// ════════════════════════════════════════════════════════
package com.nexacity.app.services;

import android.content.Context;
import android.content.SharedPreferences;

public class ServicesProvider {

    private static final String PREFS = "nexacity_settings";

    // ── Ключи настроек ────────────────────────────────────
    public static final String KEY_MAPS         = "provider_maps";
    public static final String KEY_NAVIGATION   = "provider_navigation";
    public static final String KEY_PAYMENTS     = "provider_payments";
    public static final String KEY_PUSH         = "provider_push";
    public static final String KEY_AUTH         = "provider_auth";
    public static final String KEY_SPEECH       = "provider_speech";
    public static final String KEY_ANALYTICS    = "provider_analytics";

    // ── Значения провайдеров ──────────────────────────────
    // Карты
    public static final String MAPS_GOOGLE      = "GOOGLE";
    public static final String MAPS_YANDEX      = "YANDEX";

    // Навигация / маршруты
    public static final String NAV_GOOGLE       = "GOOGLE";
    public static final String NAV_YANDEX       = "YANDEX";

    // Платежи
    public static final String PAY_SBER         = "SBERPAY";
    public static final String PAY_YOO          = "YOOKASSA";   // Яндекс ЮКасса
    public static final String PAY_TINKOFF      = "TINKOFF";

    // Push-уведомления
    public static final String PUSH_FCM         = "FCM";        // Firebase
    public static final String PUSH_HMS         = "HMS";        // Huawei (если нет GMS)
    public static final String PUSH_RUSTORE     = "RUSTORE";    // Российский магазин

    // Вход через соцсети
    public static final String AUTH_GOOGLE      = "GOOGLE";
    public static final String AUTH_YANDEX      = "YANDEX";
    public static final String AUTH_VK          = "VK";
    public static final String AUTH_PHONE       = "PHONE";

    // Распознавание речи
    public static final String SPEECH_GOOGLE    = "GOOGLE";
    public static final String SPEECH_YANDEX    = "YANDEX";     // Яндекс SpeechKit

    // Аналитика
    public static final String ANALYTICS_FIREBASE   = "FIREBASE";
    public static final String ANALYTICS_APPMETRICA = "APPMETRICA"; // Яндекс AppMetrica
    public static final String ANALYTICS_BOTH       = "BOTH";

    // ── Геттеры ───────────────────────────────────────────
    public static String getMaps(Context ctx) {
        return get(ctx, KEY_MAPS, MAPS_GOOGLE);
    }
    public static String getNavigation(Context ctx) {
        return get(ctx, KEY_NAVIGATION, NAV_GOOGLE);
    }
    public static String getPayments(Context ctx) {
        return get(ctx, KEY_PAYMENTS, PAY_YOO);
    }
    public static String getPush(Context ctx) {
        return get(ctx, KEY_PUSH, PUSH_FCM);
    }
    public static String getSpeech(Context ctx) {
        return get(ctx, KEY_SPEECH, SPEECH_GOOGLE);
    }
    public static String getAnalytics(Context ctx) {
        return get(ctx, KEY_ANALYTICS, ANALYTICS_FIREBASE);
    }

    // ── Сеттеры ───────────────────────────────────────────
    public static void setMaps(Context ctx, String v)      { set(ctx, KEY_MAPS, v); }
    public static void setNavigation(Context ctx, String v){ set(ctx, KEY_NAVIGATION, v); }
    public static void setPayments(Context ctx, String v)  { set(ctx, KEY_PAYMENTS, v); }
    public static void setPush(Context ctx, String v)      { set(ctx, KEY_PUSH, v); }
    public static void setSpeech(Context ctx, String v)    { set(ctx, KEY_SPEECH, v); }
    public static void setAnalytics(Context ctx, String v) { set(ctx, KEY_ANALYTICS, v); }

    // ── Удобные проверки ──────────────────────────────────
    public static boolean isYandexMaps(Context ctx)     { return MAPS_YANDEX.equals(getMaps(ctx)); }
    public static boolean isYandexNav(Context ctx)      { return NAV_YANDEX.equals(getNavigation(ctx)); }
    public static boolean isYandexSpeech(Context ctx)   { return SPEECH_YANDEX.equals(getSpeech(ctx)); }
    public static boolean isYandexAnalytics(Context ctx){ return ANALYTICS_APPMETRICA.equals(getAnalytics(ctx)) || ANALYTICS_BOTH.equals(getAnalytics(ctx)); }

    // ── Внутренние хелперы ────────────────────────────────
    private static String get(Context ctx, String key, String def) {
        return prefs(ctx).getString(key, def);
    }
    private static void set(Context ctx, String key, String value) {
        prefs(ctx).edit().putString(key, value).apply();
    }
    private static SharedPreferences prefs(Context ctx) {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
