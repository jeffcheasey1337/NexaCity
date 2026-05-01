package com.nexacity.app.biometric;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.*;
import android.util.Base64;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.biometric.*;
import androidx.fragment.app.FragmentActivity;
import com.nexacity.app.utils.SessionManager;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.concurrent.Executor;
import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;

public class BiometricAuthManager {

    private static final String TAG       = "BiometricAuth";
    private static final String KEY_ALIAS = "nexacity_biometric_key";
    private static final String PREFS     = "biometric_prefs";
    private static final String KEY_IV    = "encrypted_iv";
    private static final String KEY_TOKEN = "encrypted_token";

    public interface Callback {
        void onSuccess();
        void onFailure(String reason);
        void onNotAvailable();
    }

    private final Context ctx;

    public BiometricAuthManager(Context ctx) {
        this.ctx = ctx.getApplicationContext();
    }

    // ── Проверить доступность биометрии ──────────────────
    public boolean isAvailable() {
        BiometricManager mgr = BiometricManager.from(ctx);
        int result = mgr.canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG |
            BiometricManager.Authenticators.DEVICE_CREDENTIAL);
        return result == BiometricManager.BIOMETRIC_SUCCESS;
    }

    // ── Сохранить токен зашифрованным ────────────────────
    public boolean saveToken(String token) {
        try {
            SecretKey key = getOrCreateKey();
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, key);

            byte[] iv           = cipher.getIV();
            byte[] encryptedData = cipher.doFinal(
                token.getBytes(StandardCharsets.UTF_8));

            SharedPreferences.Editor editor =
                ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit();
            editor.putString(KEY_IV,    Base64.encodeToString(iv,            Base64.DEFAULT));
            editor.putString(KEY_TOKEN, Base64.encodeToString(encryptedData, Base64.DEFAULT));
            editor.apply();

            Log.d(TAG, "Token saved securely");
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Failed to save token: " + e.getMessage());
            return false;
        }
    }

    // ── Биометрическая аутентификация ─────────────────────
    public void authenticate(FragmentActivity activity, Callback callback) {
        if (!isAvailable()) { callback.onNotAvailable(); return; }
        if (!hasSavedToken())  { callback.onFailure("Нет сохранённого токена"); return; }

        Executor executor = activity.getMainExecutor();

        BiometricPrompt.PromptInfo promptInfo = new BiometricPrompt.PromptInfo.Builder()
            .setTitle("Вход в NexaCity")
            .setSubtitle("Используй биометрию для входа")
            .setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_STRONG |
                BiometricManager.Authenticators.DEVICE_CREDENTIAL)
            .build();

        try {
            // Подготовить Cipher для расшифровки
            SecretKey key    = getOrCreateKey();
            Cipher cipher    = Cipher.getInstance("AES/GCM/NoPadding");
            SharedPreferences prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            byte[] iv = Base64.decode(prefs.getString(KEY_IV, ""), Base64.DEFAULT);
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(128, iv));

            BiometricPrompt.CryptoObject cryptoObject =
                new BiometricPrompt.CryptoObject(cipher);

            BiometricPrompt prompt = new BiometricPrompt(activity, executor,
                new BiometricPrompt.AuthenticationCallback() {
                    @Override
                    public void onAuthenticationSucceeded(
                            @NonNull BiometricPrompt.AuthenticationResult result) {
                        try {
                            // Расшифровать токен
                            Cipher decryptCipher = result.getCryptoObject().getCipher();
                            SharedPreferences p =
                                ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
                            byte[] encrypted = Base64.decode(
                                p.getString(KEY_TOKEN, ""), Base64.DEFAULT);
                            String token = new String(
                                decryptCipher.doFinal(encrypted), StandardCharsets.UTF_8);

                            // Восстановить сессию
                            SessionManager.get(ctx).restoreFromToken(token);
                            Log.i(TAG, "Biometric auth succeeded");
                            callback.onSuccess();
                        } catch (Exception e) {
                            Log.e(TAG, "Decrypt failed: " + e.getMessage());
                            callback.onFailure("Ошибка расшифровки");
                        }
                    }
                    @Override
                    public void onAuthenticationError(int code, @NonNull CharSequence msg) {
                        if (code == BiometricPrompt.ERROR_USER_CANCELED ||
                            code == BiometricPrompt.ERROR_NEGATIVE_BUTTON) {
                            callback.onFailure("cancelled");
                        } else {
                            callback.onFailure(msg.toString());
                        }
                    }
                    @Override
                    public void onAuthenticationFailed() {
                        Log.w(TAG, "Biometric failed (wrong finger/face)");
                        // Не вызываем callback — BiometricPrompt сам повторяет
                    }
                });

            prompt.authenticate(promptInfo, cryptoObject);

        } catch (Exception e) {
            Log.e(TAG, "Auth setup error: " + e.getMessage());
            callback.onFailure(e.getMessage());
        }
    }

    // ── Очистить сохранённый токен ────────────────────────
    public void clearToken() {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().clear().apply();
        try {
            KeyStore ks = KeyStore.getInstance("AndroidKeyStore");
            ks.load(null);
            ks.deleteEntry(KEY_ALIAS);
        } catch (Exception ignored) {}
    }

    public boolean hasSavedToken() {
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return prefs.contains(KEY_TOKEN) && prefs.contains(KEY_IV);
    }

    // ── Создать/получить ключ из Android Keystore ─────────
    private SecretKey getOrCreateKey() throws Exception {
        KeyStore ks = KeyStore.getInstance("AndroidKeyStore");
        ks.load(null);

        if (ks.containsAlias(KEY_ALIAS)) {
            return ((KeyStore.SecretKeyEntry) ks.getEntry(KEY_ALIAS, null)).getSecretKey();
        }

        KeyGenerator kg = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
        kg.init(new KeyGenParameterSpec.Builder(KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setUserAuthenticationRequired(true)
            .setUserAuthenticationParameters(0,
                KeyProperties.AUTH_BIOMETRIC_STRONG |
                KeyProperties.AUTH_DEVICE_CREDENTIAL)
            .setInvalidatedByBiometricEnrollment(true)
            .build());

        return kg.generateKey();
    }
}
