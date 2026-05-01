package com.nexacity.app.websocket;
import android.content.Context;
import android.util.Log;
import com.google.gson.Gson;
import com.nexacity.app.BuildConfig;
import com.nexacity.app.utils.SessionManager;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
public class NexaWebSocketClient {
    private static final String TAG = "NexaWS";
    private static volatile NexaWebSocketClient INSTANCE;
    private final Context ctx;
    private final Gson gson = new Gson();
    private WebSocketClient ws;
    private final CopyOnWriteArrayList<MessageListener> listeners = new CopyOnWriteArrayList<>();
    public interface MessageListener { void onMessage(String topic, String payload); }
    private NexaWebSocketClient(Context ctx) { this.ctx = ctx.getApplicationContext(); }
    public static NexaWebSocketClient getInstance() {
        return INSTANCE;
    }
    public static NexaWebSocketClient get(Context ctx, long chatId) { return get(ctx); }
    public static NexaWebSocketClient get(Context ctx) {
        if (INSTANCE == null) synchronized (NexaWebSocketClient.class) {
            if (INSTANCE == null) INSTANCE = new NexaWebSocketClient(ctx);
        }
        return INSTANCE;
    }
    public void connect() {
        try {
            String url = BuildConfig.BASE_URL.replace("http", "ws").replace("/api/v1/", "/ws");
            String token = SessionManager.get(ctx).getAccessToken();
            Map<String, String> headers = new HashMap<>();
            if (token != null) headers.put("Authorization", "Bearer " + token);
            ws = new WebSocketClient(new URI(url), new org.java_websocket.drafts.Draft_6455(), headers, 5000) {
                @Override public void onOpen(ServerHandshake h) { Log.d(TAG, "connected"); }
                @Override public void onMessage(String msg) { notifyListeners("", msg); }
                @Override public void onClose(int c, String r, boolean remote) { Log.d(TAG, "closed"); }
                @Override public void onError(Exception e) { Log.e(TAG, "error", e); }
            };
            ws.connect();
        } catch (Exception e) { Log.e(TAG, "connect failed", e); }
    }
    public void send(String payload) {
        if (ws != null && ws.isOpen()) ws.send(payload);
    }
    public void sendCourierLocation(String json) { send(json); }
    public void subscribe(String topic, MessageListener l) { listeners.add(l); }
    public void unsubscribe(MessageListener l) { listeners.remove(l); }
    private void notifyListeners(String topic, String payload) {
        for (MessageListener l : listeners) l.onMessage(topic, payload);
    }
    public void disconnect() { if (ws != null) ws.close(); }

    // ── Inner DTOs ─────────────────────────────────────────────
    public static class WsOrderStatus {
        public long orderId; public String status, courierName, courierPhone;
        public double courierLat, courierLng; public int etaMinutes;
    }
    public static class WsRideStatus {
        public long rideId; public String status, driverName, driverPhone;
        public double driverLat, driverLng; public int etaMinutes;
        public String carModel, carPlate;
    }
    public static class WsNotification {
        public String title, body, type, deepLink; public long id;
    }
    public static class WsMessage {
        public long id, chatId, senderId; public String text, type, mediaUrl;
        public long createdAt; public boolean isRead;
    }
}