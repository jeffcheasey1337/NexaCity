package com.nexacity.app.ui.settings;

import android.os.Bundle;
import android.view.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import com.nexacity.app.databinding.FragmentServicesSettingsBinding;
import com.nexacity.app.services.ServicesProvider;

/**
 * ServicesSettingsFragment — экран «Сервисы и провайдеры».
 *
 * Доступен через: Настройки → Сервисы и провайдеры
 *
 * Содержит выбор для:
 *  1. Карты          — Google Maps / Яндекс Карты
 *  2. Навигация      — Google Maps / Яндекс Навигатор
 *  3. Платежи        — ЮКасса / SberPay / Tinkoff Pay
 *  4. Голос          — Google Speech / Яндекс SpeechKit
 *  5. Аналитика      — Firebase / AppMetrica / Оба
 *
 * Каждый раздел содержит Radio-кнопки и кнопку «?»
 * с подробным объяснением когда что лучше.
 */
public class ServicesSettingsFragment extends Fragment {

    private FragmentServicesSettingsBinding b;

    @Override
    public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        b = FragmentServicesSettingsBinding.inflate(i, c, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        b.toolbar.setNavigationOnClickListener(v ->
            Navigation.findNavController(requireView()).popBackStack());

        loadCurrentSettings();
        setupListeners();
    }

    private void loadCurrentSettings() {
        // Карты
        String maps = ServicesProvider.getMaps(requireContext());
        b.radioMapsGoogle.setChecked(ServicesProvider.MAPS_GOOGLE.equals(maps));
        b.radioMapsYandex.setChecked(ServicesProvider.MAPS_YANDEX.equals(maps));

        // Навигация
        String nav = ServicesProvider.getNavigation(requireContext());
        b.radioNavGoogle.setChecked(ServicesProvider.NAV_GOOGLE.equals(nav));
        b.radioNavYandex.setChecked(ServicesProvider.NAV_YANDEX.equals(nav));

        // Платежи
        String pay = ServicesProvider.getPayments(requireContext());
        b.radioPayYoo.setChecked(ServicesProvider.PAY_YOO.equals(pay));
        b.radioPaySber.setChecked(ServicesProvider.PAY_SBER.equals(pay));
        b.radioPayTinkoff.setChecked(ServicesProvider.PAY_TINKOFF.equals(pay));

        // Голос
        String speech = ServicesProvider.getSpeech(requireContext());
        b.radioSpeechGoogle.setChecked(ServicesProvider.SPEECH_GOOGLE.equals(speech));
        b.radioSpeechYandex.setChecked(ServicesProvider.SPEECH_YANDEX.equals(speech));

        // Аналитика
        String analytics = ServicesProvider.getAnalytics(requireContext());
        b.radioAnalyticsFirebase.setChecked(ServicesProvider.ANALYTICS_FIREBASE.equals(analytics));
        b.radioAnalyticsAppmetrica.setChecked(ServicesProvider.ANALYTICS_APPMETRICA.equals(analytics));
        b.radioAnalyticsBoth.setChecked(ServicesProvider.ANALYTICS_BOTH.equals(analytics));
    }

    private void setupListeners() {
        // ── Карты ──
        b.radioMapsGoogle.setOnCheckedChangeListener((v, c) -> {
            if (c) ServicesProvider.setMaps(requireContext(), ServicesProvider.MAPS_GOOGLE);
        });
        b.radioMapsYandex.setOnCheckedChangeListener((v, c) -> {
            if (c) ServicesProvider.setMaps(requireContext(), ServicesProvider.MAPS_YANDEX);
        });
        b.btnMapsInfo.setOnClickListener(v -> showInfo("Карты",
            "🗺 Google Maps\n"
            + "• Точнее за пределами России\n"
            + "• Лучший Street View и спутник\n"
            + "• Лучше для зарубежных поездок\n\n"
            + "🗺 Яндекс Карты\n"
            + "• Лучшее покрытие улиц России и СНГ\n"
            + "• Точные пробки в реальном времени\n"
            + "• Маршруты внутри ТЦ и аэропортов\n"
            + "• Панорамы улиц России\n\n"
            + "✅ Совет: выбери Яндекс, если живёшь в России."));

        // ── Навигация ──
        b.radioNavGoogle.setOnCheckedChangeListener((v, c) -> {
            if (c) ServicesProvider.setNavigation(requireContext(), ServicesProvider.NAV_GOOGLE);
        });
        b.radioNavYandex.setOnCheckedChangeListener((v, c) -> {
            if (c) ServicesProvider.setNavigation(requireContext(), ServicesProvider.NAV_YANDEX);
        });
        b.btnNavInfo.setOnClickListener(v -> showInfo("Навигация и маршруты",
            "🧭 Google Маршруты\n"
            + "• Точные данные о пробках за рубежом\n"
            + "• Хорошо работает с общественным транспортом\n"
            + "• Привычный голос на русском\n\n"
            + "🧭 Яндекс Навигатор\n"
            + "• Лучшие пробки в городах России\n"
            + "• Предупреждения о камерах\n"
            + "• Маршруты с учётом ремонтов и перекрытий\n"
            + "• Голосовые пакеты (Алиса, знаменитости)\n"
            + "• Офлайн-карты для езды без интернета\n\n"
            + "✅ Совет: Яндекс Навигатор — лучший выбор для РФ."));

        // ── Платежи ──
        b.radioPayYoo.setOnCheckedChangeListener((v, c) -> {
            if (c) ServicesProvider.setPayments(requireContext(), ServicesProvider.PAY_YOO);
        });
        b.radioPaySber.setOnCheckedChangeListener((v, c) -> {
            if (c) ServicesProvider.setPayments(requireContext(), ServicesProvider.PAY_SBER);
        });
        b.radioPayTinkoff.setOnCheckedChangeListener((v, c) -> {
            if (c) ServicesProvider.setPayments(requireContext(), ServicesProvider.PAY_TINKOFF);
        });
        b.btnPayInfo.setOnClickListener(v -> showInfo("Платёжный сервис",
            "💳 ЮКасса (Яндекс) — рекомендуется\n"
            + "• Принимает все карты, СБП, ЮMoney, SberPay\n"
            + "• Самый популярный шлюз в России\n"
            + "• Простое подключение для продавцов\n"
            + "• Комиссия: ~3.5%\n\n"
            + "💳 SberPay\n"
            + "• Оплата без ввода карты (из Сбербанк Онлайн)\n"
            + "• Огромная аудитория (90М+ клиентов)\n"
            + "• Только карты Сбербанка\n"
            + "• Комиссия: ~2.5%\n\n"
            + "💳 Tinkoff Pay\n"
            + "• Быстрая оплата для клиентов Т-Банка\n"
            + "• Комиссия: ~2.9%\n\n"
            + "✅ Совет: выбери ЮКасса — принимает всё."));

        // ── Голосовой поиск ──
        b.radioSpeechGoogle.setOnCheckedChangeListener((v, c) -> {
            if (c) ServicesProvider.setSpeech(requireContext(), ServicesProvider.SPEECH_GOOGLE);
        });
        b.radioSpeechYandex.setOnCheckedChangeListener((v, c) -> {
            if (c) ServicesProvider.setSpeech(requireContext(), ServicesProvider.SPEECH_YANDEX);
        });
        b.btnSpeechInfo.setOnClickListener(v -> showInfo("Распознавание речи",
            "🎙 Google Speech\n"
            + "• Встроен в Android, не нужен доп. SDK\n"
            + "• Бесплатен без ограничений\n"
            + "• Работает на всех Android-устройствах\n"
            + "• Требует подключения к интернету\n\n"
            + "🎙 Яндекс SpeechKit\n"
            + "• Лучшее понимание русского языка\n"
            + "• Учитывает акценты и диалекты\n"
            + "• Есть офлайн-модель\n"
            + "• Понимает узкоспециальные термины\n"
            + "• Нужен отдельный API-ключ\n\n"
            + "✅ Совет: Яндекс точнее для русской речи,\n"
            + "Google — если не хочешь настраивать ключ."));

        // ── Аналитика ──
        b.radioAnalyticsFirebase.setOnCheckedChangeListener((v, c) -> {
            if (c) ServicesProvider.setAnalytics(requireContext(), ServicesProvider.ANALYTICS_FIREBASE);
        });
        b.radioAnalyticsAppmetrica.setOnCheckedChangeListener((v, c) -> {
            if (c) ServicesProvider.setAnalytics(requireContext(), ServicesProvider.ANALYTICS_APPMETRICA);
        });
        b.radioAnalyticsBoth.setOnCheckedChangeListener((v, c) -> {
            if (c) ServicesProvider.setAnalytics(requireContext(), ServicesProvider.ANALYTICS_BOTH);
        });
        b.btnAnalyticsInfo.setOnClickListener(v -> showInfo("Аналитика",
            "📊 Firebase Analytics\n"
            + "• Бесплатно, без лимитов событий\n"
            + "• Интеграция с Crashlytics и A/B тестами\n"
            + "• BigQuery для глубокого анализа\n"
            + "• Данные хранятся на серверах Google (США)\n\n"
            + "📊 Яндекс AppMetrica\n"
            + "• Данные хранятся в России (ФЗ-152)\n"
            + "• Работает без GMS (Huawei и др.)\n"
            + "• Лучшие воронки и аттрибуция\n"
            + "• Бесплатно до 1 млрд событий/месяц\n\n"
            + "📊 Оба сервиса — рекомендуется\n"
            + "• Firebase для A/B тестов\n"
            + "• AppMetrica для соответствия ФЗ-152\n\n"
            + "✅ Совет: выбери «Оба» — данных\n"
            + "будет больше, а затрат никаких."));
    }

    private void showInfo(String title, String message) {
        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("Понятно", null)
            .show();
    }

    @Override public void onDestroyView() { super.onDestroyView(); b = null; }
}
