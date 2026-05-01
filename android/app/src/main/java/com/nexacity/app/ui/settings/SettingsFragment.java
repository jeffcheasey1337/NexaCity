package com.nexacity.app.ui.settings;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.*;
import androidx.annotation.*;
import androidx.biometric.*;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.nexacity.app.R;
import com.nexacity.app.databinding.FragmentSettingsBinding;
import com.nexacity.app.db.NexaCityDatabase;
import com.nexacity.app.utils.SessionManager;

public class SettingsFragment extends Fragment {

    private static final String PREFS = "nexacity_settings";
    private FragmentSettingsBinding b;
    private SharedPreferences prefs;

    @Override
    public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        b = FragmentSettingsBinding.inflate(i, c, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        prefs = requireContext().getSharedPreferences(PREFS, android.content.Context.MODE_PRIVATE);

        b.btnBack.setOnClickListener(v ->
            Navigation.findNavController(requireView()).popBackStack());

        loadSettings();
        setupListeners();
    }

    // ── Загрузить сохранённые настройки ──────────────────
    private void loadSettings() {
        // Уведомления по типам
        b.switchNotifOrders.setChecked(prefs.getBoolean("notif_orders",   true));
        b.switchNotifTaxi.setChecked(  prefs.getBoolean("notif_taxi",     true));
        b.switchNotifPromo.setChecked( prefs.getBoolean("notif_promo",    true));
        b.switchNotifChat.setChecked(  prefs.getBoolean("notif_chat",     true));
        b.switchNotifSocial.setChecked(prefs.getBoolean("notif_social",   false));

        // Биометрия
        b.switchBiometric.setChecked(prefs.getBoolean("biometric", false));
        // Показать переключатель только если биометрия доступна
        boolean biometricAvailable = isBiometricAvailable();
        b.cardBiometric.setVisibility(biometricAvailable
            ? View.VISIBLE : View.GONE);

        // Тёмная тема
        b.switchDarkTheme.setChecked(prefs.getBoolean("dark_theme", false));

        // Язык
        String lang = prefs.getString("language", "ru");
        b.spinnerLanguage.setSelection("ru".equals(lang) ? 0 : 1);
    }

    // ── Подписки на изменения ─────────────────────────────
    private void setupListeners() {
        // Уведомления
        b.switchNotifOrders.setOnCheckedChangeListener((v, c) ->
            prefs.edit().putBoolean("notif_orders", c).apply());
        b.switchNotifTaxi.setOnCheckedChangeListener((v, c) ->
            prefs.edit().putBoolean("notif_taxi", c).apply());
        b.switchNotifPromo.setOnCheckedChangeListener((v, c) ->
            prefs.edit().putBoolean("notif_promo", c).apply());
        b.switchNotifChat.setOnCheckedChangeListener((v, c) ->
            prefs.edit().putBoolean("notif_chat", c).apply());
        b.switchNotifSocial.setOnCheckedChangeListener((v, c) ->
            prefs.edit().putBoolean("notif_social", c).apply());

        // Биометрия — запрашивает подтверждение
        b.switchBiometric.setOnCheckedChangeListener((v, checked) -> {
            if (checked) {
                authenticateBiometric(success -> {
                    if (success) {
                        prefs.edit().putBoolean("biometric", true).apply();
                    } else {
                        b.switchBiometric.setChecked(false);
                    }
                });
            } else {
                prefs.edit().putBoolean("biometric", false).apply();
            }
        });

        // Тёмная тема
        b.switchDarkTheme.setOnCheckedChangeListener((v, checked) -> {
            prefs.edit().putBoolean("dark_theme", checked).apply();
            int mode = checked
                ? androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES
                : androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO;
            androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(mode);
        });

        // Язык
        b.spinnerLanguage.setOnItemSelectedListener(
            new android.widget.AdapterView.OnItemSelectedListener() {
                @Override public void onItemSelected(android.widget.AdapterView<?> p,
                                                      View v, int pos, long id) {
                    String lang = pos == 0 ? "ru" : "en";
                    prefs.edit().putString("language", lang).apply();
                }
                @Override public void onNothingSelected(android.widget.AdapterView<?> p) {}
            });

        // Очистить кэш
        b.rowClearCache.setOnClickListener(v -> clearCache());

        // О приложении
        b.rowAbout.setOnClickListener(v -> showAbout());
    }

    // ── Биометрия ─────────────────────────────────────────
    private void authenticateBiometric(java.util.function.Consumer<Boolean> callback) {
        BiometricPrompt prompt = new BiometricPrompt(this,
            requireContext().getMainExecutor(),
            new BiometricPrompt.AuthenticationCallback() {
                @Override public void onAuthenticationSucceeded(
                        @NonNull BiometricPrompt.AuthenticationResult r) {
                    callback.accept(true);
                }
                @Override public void onAuthenticationFailed() {
                    callback.accept(false);
                }
                @Override public void onAuthenticationError(int code, @NonNull CharSequence msg) {
                    callback.accept(false);
                }
            });

        BiometricPrompt.PromptInfo info = new BiometricPrompt.PromptInfo.Builder()
            .setTitle("Включить вход по биометрии")
            .setSubtitle("Подтверди свою личность")
            .setNegativeButtonText("Отмена")
            .build();

        prompt.authenticate(info);
    }

    private boolean isBiometricAvailable() {
        BiometricManager mgr = BiometricManager.from(requireContext());
        return mgr.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)
            == BiometricManager.BIOMETRIC_SUCCESS;
    }

    // ── Очистка кэша ──────────────────────────────────────
    private void clearCache() {
        new android.app.AlertDialog.Builder(requireContext())
            .setTitle("Очистить кэш?")
            .setMessage("Локальные данные будут удалены. Приложение загрузит данные заново.")
            .setPositiveButton("Очистить", (d, w) -> {
                new Thread(() -> {
                    NexaCityDatabase.get(requireContext()).clearAllTables();
                    com.bumptech.glide.Glide.get(requireContext()).clearDiskCache();
                    requireActivity().runOnUiThread(() -> {
                        updateCacheSize();
                        com.google.android.material.snackbar.Snackbar
                            .make(requireView(), "Кэш очищен", 2000).show();
                    });
                }).start();
            })
            .setNegativeButton("Отмена", null)
            .show();
    }

    private void updateCacheSize() {
        new Thread(() -> {
            long bytes = requireContext().getCacheDir().length();
            String size = android.text.format.Formatter
                .formatFileSize(requireContext(), bytes);
            requireActivity().runOnUiThread(() ->
                b.tvCacheSize.setText(size));
        }).start();
    }

    private void showAbout() {
        String version = "1.0.0";
        new android.app.AlertDialog.Builder(requireContext())
            .setTitle("NexaCity")
            .setMessage("Версия " + version + "\n\nГородская суперплатформа\n© 2025 NexaCity")
            .setPositiveButton("OK", null)
            .show();
    }

    @Override public void onResume() { super.onResume(); updateCacheSize(); }
    @Override public void onDestroyView() { super.onDestroyView(); b = null; }
}
