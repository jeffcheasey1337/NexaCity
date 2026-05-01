// ════════════════════════════════════════════════════════
// RuStorePushManager.java — push через RuStore
// ════════════════════════════════════════════════════════
package com.nexacity.app.push.rustore;

import android.content.Context;
import android.util.Log;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.push.huawei.PushTokenRequest;

/**
 * RuStorePushManager — push-уведомления через RuStore.
 *
 * RuStore — российский магазин приложений от VK и Минцифры.
 * Работает на всех Android-устройствах (в том числе без GMS/HMS).
 * Обязателен для публикации в RuStore.
 *
 * Подключение (build.gradle):
 *   implementation 'ru.rustore.sdk:pushclient:2.2.0'
 *
 * Инициализация в Application.onCreate():
 *   RuStorePushClient.INSTANCE.init(
 *       application = this,
 *       projectId   = "ВАШ_RUSTORE_PROJECT_ID",
 *       logLevel    = logger.DEBUG
 *   );
 *
 * AndroidManifest:
 *   <service android:name=".push.rustore.RuStorePushService"
 *            android:exported="true">
 *       <intent-filter>
 *           <action android:name="ru.rustore.sdk.pushclient.MESSAGING_EVENT"/>
 *       </intent-filter>
 *   </service>
 *
 * Документация: https://help.rustore.ru/rustore/for_developers/developer-documentation/sdk_push-notifications/
 */
public class RuStorePushManager {

    private static final String TAG = "RuStorePush";

    // ── Получить RuStore токен ────────────────────────────
    public static void getToken(Context ctx, TokenCallback callback) {
        try {
            Class<?> clientClass = Class.forName("ru.rustore.sdk.pushclient.RuStorePushClient");
            Object client = clientClass.getField("INSTANCE").get(null);

            // RuStorePushClient.INSTANCE.getToken()
            // Возвращает Task<String> аналогично Firebase
            Object task = clientClass.getMethod("getToken").invoke(client);
            // Навешиваем listener на Task
            task.getClass().getMethod("addOnSuccessListener",
                java.util.function.Consumer.class)
                .invoke(task, (java.util.function.Consumer<String>) token -> {
                    Log.i(TAG, "RuStore токен получен");
                    registerOnServer(ctx, token);
                    callback.onToken(token);
                });
            task.getClass().getMethod("addOnFailureListener",
                java.util.function.Consumer.class)
                .invoke(task, (java.util.function.Consumer<Throwable>) t -> {
                    Log.e(TAG, "Ошибка RuStore токена: " + t.getMessage());
                    callback.onToken(null);
                });

        } catch (ClassNotFoundException e) {
            Log.w(TAG, "RuStore Push SDK не найден. Добавь: " +
                "implementation 'ru.rustore.sdk:pushclient:2.2.0'");
            callback.onToken(null);
        } catch (Exception e) {
            Log.e(TAG, "getToken error: " + e.getMessage());
            callback.onToken(null);
        }
    }

    private static void registerOnServer(Context ctx, String token) {
        RetrofitClient.api()
            .registerPushToken(new com.nexacity.app.push.huawei.PushTokenRequest(token, "RUSTORE"))
            .enqueue(new retrofit2.Callback<com.nexacity.app.model.ApiResponse<Void>>() {
                @Override public void onResponse(retrofit2.Call<com.nexacity.app.model.ApiResponse<Void>> c, retrofit2.Response<com.nexacity.app.model.ApiResponse<Void>> r) {
                    Log.i(TAG, "RuStore токен зарегистрирован");
                }
                @Override public void onFailure(retrofit2.Call<com.nexacity.app.model.ApiResponse<Void>> c, Throwable t) {
                    Log.e(TAG, "Ошибка регистрации: " + t.getMessage());
                }
            });
    }

    public interface TokenCallback { void onToken(String token); }
}

// ════════════════════════════════════════════════════════
// RuStorePushService.java — обработка push от RuStore
// Аналогичен NexaFcmService
// ════════════════════════════════════════════════════════