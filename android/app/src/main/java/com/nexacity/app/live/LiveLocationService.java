package com.nexacity.app.live;
import android.annotation.SuppressLint;
import android.app.*;
import android.content.Intent;
import android.os.*;
import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import com.google.android.gms.location.*;
import com.nexacity.app.NexaCityApp;
import com.nexacity.app.R;
import com.nexacity.app.websocket.NexaWebSocketClient;
import org.json.JSONObject;
public class LiveLocationService extends Service {
    private FusedLocationProviderClient fusedClient;
    private LocationCallback locationCallback;
    private long orderId = -1;
    @Override public IBinder onBind(Intent i) { return null; }
    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null) orderId = intent.getLongExtra("orderId", -1);
        startForeground(1, buildNotification());
        startTracking();
        return START_STICKY;
    }
    @SuppressLint("MissingPermission")
    private void startTracking() {
        fusedClient = LocationServices.getFusedLocationProviderClient(this);
        LocationRequest req = new LocationRequest.Builder(5000)
            .setPriority(Priority.PRIORITY_HIGH_ACCURACY).build();
        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult result) {
                if (result.getLastLocation() != null) sendLocation(result.getLastLocation());
            }
        };
        fusedClient.requestLocationUpdates(req, locationCallback, Looper.getMainLooper());
    }
    private void sendLocation(android.location.Location loc) {
        try {
            JSONObject j = new JSONObject();
            j.put("lat", loc.getLatitude());
            j.put("lng", loc.getLongitude());
            if (orderId != -1) j.put("orderId", orderId);
            NexaWebSocketClient.get(this).send(j.toString());
        } catch (Exception ignored) {}
    }
    @Override public void onDestroy() {
        super.onDestroy();
        if (fusedClient != null && locationCallback != null)
            fusedClient.removeLocationUpdates(locationCallback);
    }
    private Notification buildNotification() {
        return new NotificationCompat.Builder(this, NexaCityApp.CH_ORDERS)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("NexaCity")
            .setContentText("Отслеживание местоположения")
            .setPriority(NotificationCompat.PRIORITY_LOW).build();
    }
}