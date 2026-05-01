package com.nexacity.app.location;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Looper;
import android.util.Log;
import com.google.android.gms.location.*;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.websocket.NexaWebSocketClient;
import org.json.JSONObject;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * LiveLocationManager — отправка GPS координат курьера каждые 3 сек через WebSocket.
 *
 * Потоки данных:
 *   Курьер:  FusedLocationProvider → LiveLocationManager → WebSocket /topic/location/{orderId}
 *   Клиент:  WebSocket subscribe /topic/location/{orderId} → анимация маркера → пересчёт ETA
 *
 * Архитектура:
 *   - Driver app: startTracking(orderId) → periodic location + WS publish
 *   - Customer app: subscribeToOrder(orderId) → animate marker on map
 */
public class LiveLocationManager {

    private static final String TAG          = "LiveLocation";
    private static final long   INTERVAL_MS  = 3000; // 3 секунды

    private static volatile LiveLocationManager INSTANCE;

    private final FusedLocationProviderClient fusedClient;
    private final Context ctx;
    private LocationCallback locationCallback;
    private Long   currentOrderId;
    private boolean isTracking = false;

    private LiveLocationManager(Context ctx) {
        this.ctx         = ctx.getApplicationContext();
        this.fusedClient = LocationServices.getFusedLocationProviderClient(ctx);
    }

    public static LiveLocationManager get(Context ctx) {
        if (INSTANCE == null) synchronized (LiveLocationManager.class) {
            if (INSTANCE == null) INSTANCE = new LiveLocationManager(ctx);
        }
        return INSTANCE;
    }

    // ── Курьер: начать трекинг ────────────────────────────
    @SuppressLint("MissingPermission")
    public void startTracking(long orderId) {
        if (isTracking) stopTracking();
        currentOrderId = orderId;
        isTracking     = true;

        LocationRequest req = new LocationRequest.Builder(INTERVAL_MS)
            .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
            .setMinUpdateIntervalMillis(2000)
            .build();

        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(LocationResult result) {
                android.location.Location loc = result.getLastLocation();
                if (loc == null || currentOrderId == null) return;
                publishLocation(currentOrderId, loc.getLatitude(), loc.getLongitude(),
                    loc.getBearing(), loc.getSpeed());
            }
        };

        fusedClient.requestLocationUpdates(req, locationCallback, Looper.getMainLooper());
        Log.i(TAG, "Location tracking started for order " + orderId);
    }

    // ── Отправить координаты через WebSocket ──────────────
    private void publishLocation(long orderId, double lat, double lng,
                                   float bearing, float speed) {
        try {
            JSONObject payload = new JSONObject();
            payload.put("orderId", orderId);
            payload.put("lat",     lat);
            payload.put("lng",     lng);
            payload.put("bearing", bearing);
            payload.put("speed",   speed);
            payload.put("ts",      System.currentTimeMillis());

            NexaWebSocketClient.get(ctx).send(payload.toString());

            Log.v(TAG, "Location sent: " + lat + "," + lng);
        } catch (Exception e) {
            Log.e(TAG, "Failed to send location: " + e.getMessage());
        }
    }

    // ── Курьер: остановить трекинг ────────────────────────
    public void stopTracking() {
        if (locationCallback != null) {
            fusedClient.removeLocationUpdates(locationCallback);
            locationCallback = null;
        }
        isTracking     = false;
        currentOrderId = null;
        Log.i(TAG, "Location tracking stopped");
    }

    public boolean isTracking() { return isTracking; }
}

// ════════════════════════════════════════════════════════
// LiveLocationFragment.java — карта с анимацией маркера
// Используется на стороне КЛИЕНТА для отслеживания курьера
// ════════════════════════════════════════════════════════