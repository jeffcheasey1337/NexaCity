// ════════════════════════════════════════════════════════
// MapsProvider.java — единый интерфейс для Google / Яндекс
// ════════════════════════════════════════════════════════
package com.nexacity.app.maps;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Система выбора провайдера карт.
 *
 * Как работает выбор:
 *  - Настройки → «Картографический сервис» → Google Maps / Яндекс Карты
 *  - Сохраняется в SharedPreferences как строка "GOOGLE" или "YANDEX"
 *  - MapsManager читает настройку и отдаёт нужную реализацию
 *
 * Когда что использовать:
 *  - Google Maps  → точнее за пределами России, лучше API (Clustering, StreetView)
 *  - Яндекс Карты → лучше покрытие в России и СНГ, пробки точнее,
 *                    пешеходные маршруты внутри ТЦ, панорамы
 *
 * В проекте используется паттерн «Стратегия»:
 *  MapController — интерфейс
 *  GoogleMapController — реализация для Google Maps SDK
 *  YandexMapController — реализация для Яндекс MapKit
 */
public class MapsProvider {

    public static final String PREF_KEY     = "map_provider";
    public static final String GOOGLE       = "GOOGLE";
    public static final String YANDEX       = "YANDEX";
    private static final String PREFS_FILE  = "nexacity_settings";

    public static String get(Context ctx) {
        return ctx.getSharedPreferences(PREFS_FILE, Context.MODE_PRIVATE)
            .getString(PREF_KEY, GOOGLE); // Google по умолчанию
    }

    public static void set(Context ctx, String provider) {
        ctx.getSharedPreferences(PREFS_FILE, Context.MODE_PRIVATE)
            .edit().putString(PREF_KEY, provider).apply();
    }

    public static boolean isYandex(Context ctx) {
        return YANDEX.equals(get(ctx));
    }

    public static boolean isGoogle(Context ctx) {
        return GOOGLE.equals(get(ctx));
    }
}

// ════════════════════════════════════════════════════════
// MapController.java — интерфейс провайдера карт
// ════════════════════════════════════════════════════════