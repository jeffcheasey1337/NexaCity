package com.nexacity.app.voice;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.speech.*;
import android.util.Log;
import java.util.ArrayList;
import java.util.Locale;

/**
 * VoiceSearchHelper — обёртка над Android SpeechRecognizer.
 *
 * Использование в SearchFragment:
 *   VoiceSearchHelper voice = new VoiceSearchHelper(requireContext(), query -> {
 *       etSearch.setText(query);
 *       doSearch(query);
 *   });
 *   btnMic.setOnClickListener(v -> voice.start());
 */
public class VoiceSearchHelper {

    private static final String TAG = "VoiceSearch";

    public interface OnResult { void onQuery(String query); }
    public interface OnState  { void onState(State state); }

    public enum State { IDLE, LISTENING, PROCESSING, ERROR }

    private final SpeechRecognizer recognizer;
    private final OnResult onResult;
    private OnState onState;

    public VoiceSearchHelper(Context ctx, OnResult onResult) {
        this.onResult   = onResult;
        this.recognizer = SpeechRecognizer.createSpeechRecognizer(ctx);

        recognizer.setRecognitionListener(new RecognitionListener() {
            @Override
            public void onReadyForSpeech(Bundle params) {
                Log.d(TAG, "Ready for speech");
                if (onState != null) onState.onState(State.LISTENING);
            }

            @Override
            public void onBeginningOfSpeech() {
                Log.d(TAG, "Speech started");
            }

            @Override
            public void onRmsChanged(float rmsdB) {
                // rmsdB от -2 до 10 — можно использовать для анимации волны
                // (передать в WaveformView)
            }

            @Override
            public void onEndOfSpeech() {
                if (onState != null) onState.onState(State.PROCESSING);
            }

            @Override
            public void onResults(Bundle results) {
                ArrayList<String> matches = results.getStringArrayList(
                    SpeechRecognizer.RESULTS_RECOGNITION);
                if (matches != null && !matches.isEmpty()) {
                    String best = matches.get(0);
                    Log.i(TAG, "Recognised: " + best);
                    if (onState != null) onState.onState(State.IDLE);
                    onResult.onQuery(best);
                }
            }

            @Override
            public void onError(int error) {
                Log.w(TAG, "Recognition error: " + error);
                if (onState != null) onState.onState(State.ERROR);
            }

            @Override public void onBufferReceived(byte[] buffer) {}
            @Override public void onPartialResults(Bundle partial) {
                // Показывать промежуточный результат в строке поиска
                ArrayList<String> partials = partial.getStringArrayList(
                    SpeechRecognizer.RESULTS_RECOGNITION);
                if (partials != null && !partials.isEmpty() && onResult != null) {
                    // Временный результат — не сохраняем в историю
                }
            }
            @Override public void onEvent(int type, Bundle params) {}
        });
    }

    public void setStateListener(OnState listener) { this.onState = listener; }

    /** Начать распознавание */
    public void start() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "ru-RU");
        intent.putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, "ru-RU");
        intent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3);
        intent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);
        intent.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 1500);
        recognizer.startListening(intent);
    }

    /** Остановить распознавание */
    public void stop() { recognizer.stopListening(); }

    /** Освободить ресурсы (вызвать в onDestroyView) */
    public void destroy() { recognizer.destroy(); }

    public static boolean isAvailable(Context ctx) {
        return SpeechRecognizer.isRecognitionAvailable(ctx);
    }
}

// ════════════════════════════════════════════════════════
// VoiceMicButton.java — кнопка микрофона с анимацией волны
// ════════════════════════════════════════════════════════