package com.nexacity.app.smarthome;

import android.content.Context;
import android.util.Log;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.model.*;
import retrofit2.*;
import java.util.*;
import java.util.function.Consumer;

/**
 * SmartHomeManager — управление умным домом из NexaCity.
 *
 * Архитектура:
 *   NexaCity App → SmartHomeManager → SmartHomeProvider (интерфейс)
 *                                   ├── YandexSmartHomeProvider
 *                                   ├── HomeAssistantProvider
 *                                   ├── TuyaCloudProvider
 *                                   └── GoogleHomeProvider
 *
 * Поддерживаемые устройства:
 *   LIGHT    — умные лампочки (вкл/выкл, яркость, цвет)
 *   THERMO   — термостат (целевая температура)
 *   LOCK     — умный замок (открыть/закрыть, статус)
 *   SOCKET   — умная розетка (вкл/выкл, мощность)
 *   CAMERA   — IP камера (просмотр потока)
 *   SENSOR   — датчики (температура, влажность, движение)
 *   CURTAIN  — шторы/жалюзи (позиция 0-100%)
 *   TV       — телевизор (вкл/выкл, громкость, источник)
 *
 * Интеграция с заказами NexaCity:
 *   → Заказ такси принят: включить свет в прихожей
 *   → Заказ еды в пути: включить духовку / подогрев тарелок
 *   → Заказ доставлен: открыть дверь (умный замок)
 *   → Начало урока: выключить TV, приглушить свет
 *   → Ночь: выключить всё (расписание)
 *
 * Настройки:
 *   Настройки → Умный дом → Выбор провайдера → Подключение → Устройства
 */
public class SmartHomeManager {

    private static final String TAG = "SmartHome";
    private static volatile SmartHomeManager INSTANCE;

    private final Context ctx;
    private SmartHomeProvider activeProvider;
    private final List<SmartDevice> devices = new ArrayList<>();

    // Ключ настройки провайдера
    public static final String KEY_PROVIDER = "smarthome_provider";
    public static final String YANDEX       = "YANDEX";
    public static final String HOME_ASSISTANT="HOME_ASSISTANT";
    public static final String TUYA         = "TUYA";
    public static final String GOOGLE       = "GOOGLE";
    public static final String NONE         = "NONE";

    private SmartHomeManager(Context ctx) {
        this.ctx = ctx.getApplicationContext();
    }

    public static SmartHomeManager get(Context ctx) {
        if (INSTANCE == null) synchronized (SmartHomeManager.class) {
            if (INSTANCE == null) INSTANCE = new SmartHomeManager(ctx);
        }
        return INSTANCE;
    }

    // ── Инициализация провайдера ──────────────────────────
    public void init() {
        String provider = ctx.getSharedPreferences("nexacity_settings",
            Context.MODE_PRIVATE).getString(KEY_PROVIDER, NONE);

        if (YANDEX.equals(provider)) activeProvider = new com.nexacity.app.smarthome.providers.YandexSmartHomeProvider(ctx);
        else if (HOME_ASSISTANT.equals(provider)) activeProvider = new com.nexacity.app.smarthome.providers.HomeAssistantProvider(ctx);
        else if (TUYA.equals(provider)) activeProvider = new com.nexacity.app.smarthome.providers.TuyaCloudProvider(ctx);
        else if (GOOGLE.equals(provider)) activeProvider = new com.nexacity.app.smarthome.providers.GoogleHomeProvider(ctx);
        else activeProvider = null;

        if (activeProvider != null) {
            activeProvider.connect(success -> {
                if (success) {
                    Log.i(TAG, "Умный дом подключён: " + provider);
                    loadDevices(null);
                }
            });
        }
    }

    // ── Загрузить список устройств ────────────────────────
    public void loadDevices(java.util.function.Consumer<java.util.List<SmartDevice>> callback) {
        if (activeProvider == null) return;
        activeProvider.getDevices(devs -> {
            devices.clear();
            devices.addAll(devs);
            Log.i(TAG, "Устройств загружено: " + devs.size());
            if (callback != null) callback.accept(devs);
        });
    }

    // ── Управление устройством ────────────────────────────

    public void turnOn(String deviceId, Consumer<Boolean> result) {
        executeCommand(deviceId, DeviceCommand.turnOn(), result);
    }

    public void turnOff(String deviceId, Consumer<Boolean> result) {
        executeCommand(deviceId, DeviceCommand.turnOff(), result);
    }

    public void setBrightness(String deviceId, int brightness, Consumer<Boolean> result) {
        executeCommand(deviceId, DeviceCommand.brightness(brightness), result);
    }

    public void setColor(String deviceId, int r, int g, int b, Consumer<Boolean> result) {
        executeCommand(deviceId, DeviceCommand.color(r, g, b), result);
    }

    public void setTemperature(String deviceId, double temp, Consumer<Boolean> result) {
        executeCommand(deviceId, DeviceCommand.temperature(temp), result);
    }

    public void openLock(String deviceId, Consumer<Boolean> result) {
        executeCommand(deviceId, DeviceCommand.lock(false), result);
    }

    public void closeLock(String deviceId, Consumer<Boolean> result) {
        executeCommand(deviceId, DeviceCommand.lock(true), result);
    }

    public void setCurtain(String deviceId, int position, Consumer<Boolean> result) {
        executeCommand(deviceId, DeviceCommand.curtain(position), result);
    }

    private void executeCommand(String deviceId, DeviceCommand cmd,
                                  Consumer<Boolean> result) {
        if (activeProvider == null) { if (result != null) result.accept(false); return; }
        activeProvider.execute(deviceId, cmd, (Boolean success) -> {
            Log.d(TAG, "Command " + cmd.type + " → device " + deviceId
                + " : " + success);
            if (result != null) result.accept(success);
        });
    }

    // ── Автоматизации (сценарии) ──────────────────────────

    /** Такси вызвано — включить свет в прихожей */
    public void triggerTaxiOrdered() {
        SmartDevice hallLight = findByRoom("прихожая", "LIGHT");
        if (hallLight != null) turnOn(hallLight.id, null);
        Log.i(TAG, "Автоматизация: такси заказано → свет в прихожей");
    }

    /** Еда в пути — включить духовку / пароварку */
    public void triggerFoodOnTheWay() {
        SmartDevice oven = findByName("духовка");
        if (oven != null) turnOn(oven.id, null);
        Log.i(TAG, "Автоматизация: еда в пути → духовка включена");
    }

    /** Заказ доставлен — открыть дверь */
    public void triggerOrderDelivered() {
        SmartDevice lock = findByType("LOCK");
        if (lock != null) {
            openLock(lock.id, success -> {
                if (success) {
                    // Закрыть через 30 секунд
                    new android.os.Handler(android.os.Looper.getMainLooper())
                        .postDelayed(() -> closeLock(lock.id, null), 30_000);
                }
            });
        }
    }

    /** Начало урока — приглушить свет, выключить TV */
    public void triggerLessonStarted() {
        devices.stream()
            .filter(d -> "TV".equals(d.type))
            .forEach(d -> turnOff(d.id, null));
        devices.stream()
            .filter(d -> "LIGHT".equals(d.type) && !"bedroom".equals(d.room))
            .forEach(d -> setBrightness(d.id, 30, null));
    }

    /** Ночной режим */
    public void triggerNightMode() {
        devices.forEach(d -> {
            if ("LIGHT".equals(d.type) || "TV".equals(d.type)) turnOff(d.id, null);
            if ("THERMO".equals(d.type)) setTemperature(d.id, 19.0, null);
            if ("CURTAIN".equals(d.type)) setCurtain(d.id, 100, null); // закрыть шторы
        });
    }

    // ── Хелперы ───────────────────────────────────────────
    private SmartDevice findByRoom(String room, String type) {
        return devices.stream()
            .filter(d -> room.equalsIgnoreCase(d.room) && type.equalsIgnoreCase(d.type))
            .findFirst().orElse(null);
    }
    private SmartDevice findByName(String name) {
        return devices.stream()
            .filter(d -> d.name != null && d.name.toLowerCase().contains(name.toLowerCase()))
            .findFirst().orElse(null);
    }
    private SmartDevice findByType(String type) {
        return devices.stream()
            .filter(d -> type.equalsIgnoreCase(d.type))
            .findFirst().orElse(null);
    }

    public List<SmartDevice> getDevices() { return Collections.unmodifiableList(devices); }
    public boolean isConnected() { return activeProvider != null; }
    public String getProviderName() {
        return activeProvider != null ? activeProvider.getName() : "Не подключён";
    }
}

// ════════════════════════════════════════════════════════
// SmartHomeProvider — интерфейс провайдера
// ════════════════════════════════════════════════════════