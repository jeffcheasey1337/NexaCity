// ════════════════════════════════════════════════════════
// YandexSmartHomeProvider.java
// API: https://yandex.ru/dev/dialogs/smart-home/
// ════════════════════════════════════════════════════════
package com.nexacity.app.smarthome.providers;

import android.content.Context;
import android.util.Log;
import com.nexacity.app.smarthome.*;
import okhttp3.*;
import org.json.*;
import java.io.IOException;
import java.util.*;
import java.util.function.Consumer;

/**
 * YandexSmartHomeProvider — управление через API Яндекс Умного дома.
 *
 * Требует:
 *   1. Пользователь авторизован через Яндекс ID
 *   2. OAuth scope: "iot:view iot:control"
 *   3. Токен сохранён в SharedPreferences
 *
 * API базовый URL: https://api.iot.yandex.net/v1.0
 *
 * Поддерживаемые устройства Яндекса:
 *   - Яндекс Станция (светильник/колонка)
 *   - Лампочки Яндекс
 *   - Термостат
 *   - Датчики (движение, дверь, температура)
 *   - Умные розетки
 *   - Шторы (если поддерживаются)
 *
 * Документация: https://yandex.ru/dev/dialogs/smart-home/doc/reference/
 */
public class YandexSmartHomeProvider implements com.nexacity.app.smarthome.SmartHomeProvider {

    private static final String TAG      = "YandexSmartHome";
    private static final String BASE_URL = "https://api.iot.yandex.net/v1.0";

    private final Context      ctx;
    private final OkHttpClient http;
    private String yandexToken;

    public YandexSmartHomeProvider(Context ctx) {
        this.ctx  = ctx.getApplicationContext();
        this.http = new OkHttpClient.Builder()
            .connectTimeout(10, java.util.concurrent.TimeUnit.SECONDS)
            .build();
    }

    @Override public String getName() { return "Яндекс Умный дом"; }

    @Override public void toggle(String deviceId, boolean on, java.util.function.Consumer<Boolean> onDone) { execute(deviceId, DeviceCommand.toggle(on), onDone); }
    @Override
    public void connect(Consumer<Boolean> onResult) {
        // Получить токен Яндекс ID из настроек
        yandexToken = ctx.getSharedPreferences("nexacity_settings", Context.MODE_PRIVATE)
            .getString("yandex_access_token", null);

        if (yandexToken == null) { onResult.accept(false); return; }

        // Проверить валидность через GET /user/info
        new Thread(() -> {
            try {
                Request req = new Request.Builder()
                    .url(BASE_URL + "/user/info")
                    .header("Authorization", "Bearer " + yandexToken)
                    .build();
                Response resp = http.newCall(req).execute();
                boolean ok = resp.isSuccessful();
                Log.i(TAG, "Connect: " + ok);
                onResult.accept(ok);
            } catch (IOException e) {
                Log.e(TAG, "connect: " + e.getMessage());
                onResult.accept(false);
            }
        }).start();
    }

    @Override
    public void getDevices(java.util.function.Consumer<java.util.List<com.nexacity.app.smarthome.SmartDevice>> onResult) {
        new Thread(() -> {
            try {
                Request req = new Request.Builder()
                    .url(BASE_URL + "/user/devices")
                    .header("Authorization", "Bearer " + yandexToken)
                    .build();
                Response resp = http.newCall(req).execute();
                if (!resp.isSuccessful() || resp.body() == null) { onResult.accept(List.of()); return; }

                JSONObject root = new JSONObject(resp.body().string());
                JSONArray rooms  = root.optJSONArray("rooms");
                List<com.nexacity.app.smarthome.SmartDevice> devices = new ArrayList<>();

                if (rooms != null) {
                    for (int i = 0; i < rooms.length(); i++) {
                        JSONObject room = rooms.getJSONObject(i);
                        String roomName = room.optString("name", "");
                        JSONArray devs  = room.optJSONArray("devices");
                        if (devs == null) continue;
                        for (int j = 0; j < devs.length(); j++) {
                            JSONObject d = devs.getJSONObject(j);
                            com.nexacity.app.smarthome.SmartDevice dev =
                                new com.nexacity.app.smarthome.SmartDevice();
                            dev.id       = d.getString("id");
                            dev.name     = d.optString("name");
                            dev.room     = roomName;
                            dev.type     = mapYandexType(d.optString("type"));
                            dev.isOnline = "online".equals(d.optString("status"));
                            dev.provider = "YANDEX";
                            // Состояние из capabilities
                            JSONArray caps = d.optJSONArray("capabilities");
                            if (caps != null) dev.isOn = parseIsOn(caps);
                            devices.add(dev);
                        }
                    }
                }
                Log.i(TAG, "Устройств Яндекс: " + devices.size());
                onResult.accept(devices);

            } catch (Exception e) {
                Log.e(TAG, "getDevices: " + e.getMessage());
                onResult.accept(List.of());
            }
        }).start();
    }

    @Override
    public void execute(String deviceId, com.nexacity.app.smarthome.DeviceCommand cmd,
                         Consumer<Boolean> onResult) {
        new Thread(() -> {
            try {
                // Преобразовать команду NexaCity → формат Яндекс API
                JSONObject capability = buildYandexCapability(cmd);
                if (capability == null) { onResult.accept(false); return; }

                JSONObject body = new JSONObject()
                    .put("devices", new JSONArray()
                        .put(new JSONObject()
                            .put("id", deviceId)
                            .put("actions", new JSONArray().put(capability))));

                Request req = new Request.Builder()
                    .url(BASE_URL + "/devices/actions")
                    .header("Authorization", "Bearer " + yandexToken)
                    .post(RequestBody.create(body.toString(),
                        MediaType.parse("application/json")))
                    .build();

                Response resp = http.newCall(req).execute();
                onResult.accept(resp.isSuccessful());

            } catch (Exception e) {
                Log.e(TAG, "execute: " + e.getMessage());
                onResult.accept(false);
            }
        }).start();
    }

    @Override public void disconnect() { yandexToken = null; }

    private JSONObject buildYandexCapability(com.nexacity.app.smarthome.DeviceCommand cmd)
            throws JSONException {
        return switch (cmd.type) {
            case "ON"  -> new JSONObject().put("type","devices.capabilities.on_off")
                .put("state",new JSONObject().put("instance","on").put("value",true));
            case "OFF" -> new JSONObject().put("type","devices.capabilities.on_off")
                .put("state",new JSONObject().put("instance","on").put("value",false));
            case "BRIGHTNESS" -> new JSONObject().put("type","devices.capabilities.range")
                .put("state",new JSONObject().put("instance","brightness")
                    .put("value",cmd.params.get("value")));
            case "TEMPERATURE" -> new JSONObject().put("type","devices.capabilities.range")
                .put("state",new JSONObject().put("instance","temperature")
                    .put("value",cmd.params.get("value")));
            default -> null;
        };
    }

    private String mapYandexType(String yType) {
        return switch (yType) {
            case "devices.types.light"               -> "LIGHT";
            case "devices.types.thermostat"          -> "THERMO";
            case "devices.types.openable.lock"       -> "LOCK";
            case "devices.types.socket"              -> "SOCKET";
            case "devices.types.sensor"              -> "SENSOR";
            case "devices.types.openable"            -> "CURTAIN";
            case "devices.types.media_device.tv"     -> "TV";
            default                                  -> "OTHER";
        };
    }

    private boolean parseIsOn(JSONArray caps) throws JSONException {
        for (int i = 0; i < caps.length(); i++) {
            JSONObject cap = caps.getJSONObject(i);
            if ("devices.capabilities.on_off".equals(cap.optString("type"))) {
                JSONObject state = cap.optJSONObject("state");
                return state != null && state.optBoolean("value", false);
            }
        }
        return false;
    }
}

// ════════════════════════════════════════════════════════
// HomeAssistantProvider.java
// API: Local REST API / WebSocket через токен
// ════════════════════════════════════════════════════════