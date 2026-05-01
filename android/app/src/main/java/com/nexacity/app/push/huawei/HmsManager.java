package com.nexacity.app.push.huawei;

import android.content.Context;
import android.util.Log;

/**
 * HmsManager — поддержка Huawei Mobile Services.
 *
 * Для чего нужно:
 *   Huawei устройства (P40, Mate 40, Nova 9 и новее) не имеют Google Mobile Services.
 *   На них не работают: Firebase Cloud Messaging, Google Maps, Google Sign-In.
 *   HMS — альтернатива от Huawei: Push Kit, Map Kit, Auth Service.
 *
 * Схема автоопределения при запуске:
 *   hasGMS → используем Firebase, Google Maps, Google Sign-In
 *   hasHMS → используем HMS Push, HMS Map Kit
 *   !hasGMS && !hasHMS → только REST API без push
 *
 * Подключение HMS (build.gradle):
 *   implementation 'com.huawei.hms:push:6.11.0.300'
 *   implementation 'com.huawei.hms:maps:6.11.1.301'
 *
 * В проекте agconnect-services.json (аналог google-services.json).
 *
 * Документация: https://developer.huawei.com/consumer/en/hms/
 */
public class HmsManager {

    private static final String TAG = "HmsManager";

    public enum Platform { GMS, HMS, NONE }

    // ── Определить доступную платформу ───────────────────
    public static Platform detect(Context ctx) {
        boolean hasGms = isGmsAvailable(ctx);
        boolean hasHms = isHmsAvailable(ctx);

        if (hasGms) {
            Log.i(TAG, "Платформа: GMS (Google) — используем Firebase, Google Maps");
            return Platform.GMS;
        }
        if (hasHms) {
            Log.i(TAG, "Платформа: HMS (Huawei) — используем HMS Push, HMS Map Kit");
            return Platform.HMS;
        }
        Log.w(TAG, "Платформа: NONE — ни GMS, ни HMS не обнаружены");
        return Platform.NONE;
    }

    private static boolean isGmsAvailable(Context ctx) {
        try {
            int result = com.google.android.gms.common.GoogleApiAvailability
                .getInstance().isGooglePlayServicesAvailable(ctx);
            return result == com.google.android.gms.common.ConnectionResult.SUCCESS;
        } catch (Exception e) { return false; }
    }

    private static boolean isHmsAvailable(Context ctx) {
        try {
            Class<?> hmsApiClass = Class.forName(
                "com.huawei.hms.api.HuaweiApiAvailability");
            Object instance = hmsApiClass.getMethod("getInstance").invoke(null);
            int result = (int) hmsApiClass
                .getMethod("isHuaweiMobileServicesAvailable", Context.class)
                .invoke(instance, ctx);
            return result == 0; // SUCCESS = 0 в HMS
        } catch (ClassNotFoundException e) {
            return false; // HMS SDK не подключён
        } catch (Exception e) {
            return false;
        }
    }

    // ── HMS Push Kit — получить токен ────────────────────
    public static void getHmsPushToken(Context ctx, TokenCallback callback) {
        new Thread(() -> {
            try {
                Class<?> hmsInstanceClass = Class.forName(
                    "com.huawei.hms.aaid.HmsInstanceId");
                Object instance = hmsInstanceClass
                    .getMethod("getInstance", Context.class).invoke(null, ctx);
                // Appid из agconnect-services.json
                String appId = getAgConnectAppId(ctx);
                String token = (String) hmsInstanceClass
                    .getMethod("getToken", String.class, String.class)
                    .invoke(instance, appId, "HCM");
                Log.i(TAG, "HMS Push token получен: " + (token != null ? token.substring(0, 20) + "..." : "null"));
                android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());
                handler.post(() -> callback.onToken(token));
            } catch (ClassNotFoundException e) {
                Log.w(TAG, "HMS Push Kit SDK не подключён");
                callback.onToken(null);
            } catch (Exception e) {
                Log.e(TAG, "Ошибка получения HMS токена: " + e.getMessage());
                callback.onToken(null);
            }
        }).start();
    }

    // ── Зарегистрировать HMS токен на сервере ────────────
    public static void registerHmsToken(Context ctx, String token) {
        if (token == null || token.isEmpty()) return;
        com.nexacity.app.api.RetrofitClient.api()
            .registerPushToken(new com.nexacity.app.push.huawei.PushTokenRequest(token))
            .enqueue(new retrofit2.Callback<com.nexacity.app.model.ApiResponse<Void>>() {
                @Override public void onResponse(retrofit2.Call<com.nexacity.app.model.ApiResponse<Void>> c, retrofit2.Response<com.nexacity.app.model.ApiResponse<Void>> r) {
                    Log.i(TAG, "HMS токен зарегистрирован на сервере");
                }
                @Override public void onFailure(retrofit2.Call<com.nexacity.app.model.ApiResponse<Void>> c, Throwable t) {
                    Log.e(TAG, "Ошибка регистрации HMS токена: " + t.getMessage());
                }
            });
    }

    private static String getAgConnectAppId(Context ctx) {
        // Читаем appId из ресурсов или BuildConfig
        try {
            int resId = ctx.getResources().getIdentifier(
                "agc_app_id", "string", ctx.getPackageName());
            if (resId != 0) return ctx.getString(resId);
        } catch (Exception ignored) {}
        return com.nexacity.app.BuildConfig.HMS_APP_ID;
    }

    public interface TokenCallback { void onToken(String token); }
}

// ════════════════════════════════════════════════════════
// HmsPushService.java — HMS аналог FirebaseMessagingService
// ════════════════════════════════════════════════════════