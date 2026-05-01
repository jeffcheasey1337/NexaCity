package com.nexacity.app.websocket;
import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
public class GlobalWsListener {
    private static volatile GlobalWsListener INSTANCE;
    private final MutableLiveData<WsOrderStatus> orderStatus = new MutableLiveData<>();
    private final MutableLiveData<WsRideStatus> rideStatus = new MutableLiveData<>();
    private final MutableLiveData<WsNotification> notifications = new MutableLiveData<>();
    private GlobalWsListener(Context ctx) {}
    public static GlobalWsListener get(Context ctx) {
        if (INSTANCE == null) synchronized (GlobalWsListener.class) {
            if (INSTANCE == null) INSTANCE = new GlobalWsListener(ctx);
        }
        return INSTANCE;
    }
    public void start() {}
    public void stop() {}
    public LiveData<WsOrderStatus> getOrderStatus() { return orderStatus; }
    public LiveData<WsRideStatus> getRideStatus() { return rideStatus; }
    public LiveData<WsNotification> getNotifications() { return notifications; }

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
}