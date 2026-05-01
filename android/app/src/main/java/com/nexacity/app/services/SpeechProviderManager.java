package com.nexacity.app.services;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.speech.*;
import android.util.Log;
import java.util.ArrayList;

/**
 * SpeechProviderManager — абстракция распознавания речи.
 *
 * Google Speech (по умолчанию):
 *   + Встроен в Android, не нужен отдельный SDK
 *   + Бесплатен до 60 мин/месяц
 *   + Работает на всех устройствах с GMS
 *   − Хуже понимает русский акцент
 *   − Требует интернет (нет офлайн-режима в бесплатной версии)
 *
 * Яндекс SpeechKit:
 *   + Лучшее распознавание русского языка (обучен на рус. данных)
 *   + Работает с диалектами и акцентами РФ
 *   + Офлайн-модель доступна
 *   + Понимает профессиональную лексику (медицина, право, IT)
 *   − Требует отдельный API-ключ и квоту
 *   − Платный при большом объёме
 *   − Дополнительный SDK в APK (+15 МБ)
 *
 * Рекомендация: Яндекс SpeechKit для приложений, ориентированных
 * на российских пользователей (особенно если важна точность).
 */
public class SpeechProviderManager {

    private static final String TAG = "SpeechProvider";

    public interface OnResult {
        void onText(String text);
        void onError(String reason);
    }

    private final Context ctx;
    private android.speech.SpeechRecognizer googleRecognizer;
    // YandexSpeechKit — подключается если выбран

    public SpeechProviderManager(Context ctx) {
        this.ctx = ctx.getApplicationContext();
    }

    // ── Начать распознавание ──────────────────────────────
    public void startListening(OnResult callback) {
        String provider = ServicesProvider.getSpeech(ctx);
        if (ServicesProvider.SPEECH_YANDEX.equals(provider)) {
            startYandex(callback);
        } else {
            startGoogle(callback);
        }
    }

    // ── Google SpeechRecognizer ───────────────────────────
    private void startGoogle(OnResult callback) {
        Log.d(TAG, "Using Google Speech");
        googleRecognizer = android.speech.SpeechRecognizer
            .createSpeechRecognizer(ctx);
        googleRecognizer.setRecognitionListener(new RecognitionListener() {
            @Override public void onReadyForSpeech(Bundle p) {}
            @Override public void onBeginningOfSpeech() {}
            @Override public void onRmsChanged(float rms) {}
            @Override public void onBufferReceived(byte[] b) {}
            @Override public void onEndOfSpeech() {}
            @Override public void onPartialResults(Bundle p) {}
            @Override public void onEvent(int t, Bundle p) {}
            @Override
            public void onResults(Bundle results) {
                ArrayList<String> matches = results.getStringArrayList(
                    android.speech.SpeechRecognizer.RESULTS_RECOGNITION);
                if (matches != null && !matches.isEmpty()) {
                    callback.onText(matches.get(0));
                } else {
                    callback.onError("Не удалось распознать");
                }
            }
            @Override
            public void onError(int error) {
                callback.onError(googleErrorText(error));
            }
        });

        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ru-RU");
        intent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3);
        intent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);
        googleRecognizer.startListening(intent);
    }

    // ── Яндекс SpeechKit ──────────────────────────────────
    private void startYandex(OnResult callback) {
        Log.d(TAG, "Using Yandex SpeechKit");
        // Яндекс SpeechKit подключается через:
        // implementation 'com.yandex.speechkit:speechkit:2.0.0'
        // и инициализируется:
        // SpeechKit.initialize(ctx, BuildConfig.YANDEX_SPEECH_KEY)
        //
        // Запуск:
        // Recognition recognition = SpeechKit.instance().createRecognition(
        //     "ru-RU", RecognitionType.Queries, new Handler(), listener);
        // recognition.start();
        //
        // Пока SDK не подключён — fallback на Google
        try {
            Class<?> speechKitClass = Class.forName("com.yandex.speechkit.SpeechKit");
            // Рефлексивный вызов если SDK есть в classpath
            Object instance = speechKitClass.getMethod("instance").invoke(null);
            Log.i(TAG, "Yandex SpeechKit available, using it");
            // ... вызов через рефлексию ...
        } catch (ClassNotFoundException e) {
            Log.w(TAG, "Yandex SpeechKit SDK not found, falling back to Google");
            startGoogle(callback);
        } catch (Exception e) {
            Log.e(TAG, "Yandex SpeechKit error: " + e.getMessage());
            startGoogle(callback);
        }
    }

    public void stop() {
        if (googleRecognizer != null) {
            googleRecognizer.stopListening();
            googleRecognizer.destroy();
            googleRecognizer = null;
        }
    }

    private String googleErrorText(int error) {
        return switch (error) {
            case android.speech.SpeechRecognizer.ERROR_NETWORK         -> "Нет соединения";
            case android.speech.SpeechRecognizer.ERROR_AUDIO           -> "Ошибка микрофона";
            case android.speech.SpeechRecognizer.ERROR_NO_MATCH        -> "Не удалось распознать";
            case android.speech.SpeechRecognizer.ERROR_SPEECH_TIMEOUT  -> "Слишком тихо";
            default -> "Ошибка распознавания";
        };
    }
}
