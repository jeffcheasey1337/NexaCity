package com.nexacity.app.push.hms;

import android.content.Context;
import android.util.Log;

/**
 * HmsManager — поддержка устройств Huawei без Google Mobile Services.
 *
 * Для подключения:
 *   1. Зарегистрировать приложение на https://developer.huawei.com
 *   2. Добавить agconnect-services.json в app/
 *   3. В build.gradle (project):
 *      classpath 'com.huawei.agconnect:agcp:1.9.1.301'
 *   4. В build.gradle (app):
 *      apply plugin: 'com.huawei.agconnect'
 *      implementation 'com.huawei.hms:push:6.11.0.300'
 *      implementation 'com.huawei.hms:maps:6.11.2.301'
 *
 * Автоопределение GMS / HMS происходит в NexaCityApp.onCreate().
 * Приложение прозрачно работает на обоих платформах.
 *
 * Разница HMS vs FCM:
 *   - Push: HMS Push Kit вместо FCM → обязателен для Huawei без GMS
 *   - Карты: HMS Map Kit вместо Google Maps → полное покрытие
 *   - Геолокация: HMS Fused Location вместо Google FusedLocationProvider
 *   - Аналитика: HMS Analytics вместо Firebase Analytics
 */
public class HmsManager {

    private static final String TAG = "HmsManager";

    /** Проверить что устройство использует HMS (нет GMS) */
    public static boolean isHmsDevice(Context ctx) {
        try {
            Class<?> hmsClass = Class.forName("com.huawei.hms.api.HuaweiApiAvailability");
            Object instance   = hmsClass.getMethod("getInstance").invoke(null);
            int result        = (int) hmsClass
                .getMethod("isHuaweiMobileServicesAvailable", Context.class)
                .invoke(instance, ctx);
            return result == 0; // 0 = HMS доступен
        } catch (ClassNotFoundException e) {
            return false; // HMS SDK не подключён
        } catch (Exception e) {
            Log.e(TAG, "HMS check error: " + e.getMessage());
            return false;
        }
    }

    /** Проверить что устройство использует GMS (Google) */
    public static boolean isGmsDevice(Context ctx) {
        try {
            Class<?> gmsClass = Class.forName(
                "com.google.android.gms.common.GoogleApiAvailability");
            Object instance   = gmsClass.getMethod("getInstance").invoke(null);
            int result        = (int) gmsClass
                .getMethod("isGooglePlayServicesAvailable", Context.class)
                .invoke(instance, ctx);
            return result == 0;
        } catch (ClassNotFoundException e) {
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Получить Push-токен для текущей платформы.
     * FCM — для GMS-устройств, HMS Push Kit — для Huawei.
     */
    public static void getPushToken(Context ctx, TokenCallback callback) {
        if (isHmsDevice(ctx)) {
            getHmsPushToken(ctx, callback);
        } else {
            getFirebaseToken(callback);
        }
    }

    private static void getHmsPushToken(Context ctx, TokenCallback callback) {
        new Thread(() -> {
            try {
                // com.huawei.hms.aaid.HmsInstanceId
                Class<?> hmsId    = Class.forName("com.huawei.hms.aaid.HmsInstanceId");
                Object instance   = hmsId.getMethod("getInstance", Context.class).invoke(null, ctx);
                String appId      = ctx.getString(com.nexacity.app.R.string.hms_app_id);
                String token      = (String) hmsId
                    .getMethod("getToken", String.class, String.class)
                    .invoke(instance, appId, "HCM");
                Log.i(TAG, "HMS Push Token: " + (token != null ? token.substring(0,10) + "..." : "null"));
                callback.onToken(token, "HMS");
            } catch (Exception e) {
                Log.e(TAG, "HMS token error: " + e.getMessage());
                callback.onError(e.getMessage());
            }
        }).start();
    }

    private static void getFirebaseToken(TokenCallback callback) {
        com.google.firebase.messaging.FirebaseMessaging.getInstance()
            .getToken()
            .addOnSuccessListener(token -> {
                Log.i(TAG, "FCM Token received");
                callback.onToken(token, "FCM");
            })
            .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public interface TokenCallback {
        void onToken(String token, String provider); // provider: "FCM" | "HMS"
        void onError(String message);
    }
}

// ════════════════════════════════════════════════════════
// PushManager.java — единый менеджер Push для GMS + HMS
// ════════════════════════════════════════════════════════