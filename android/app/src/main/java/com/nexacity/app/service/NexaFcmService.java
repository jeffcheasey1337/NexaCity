// ════════════════════════════════════════════════════════
// NexaFcmService.java — Firebase Cloud Messaging
// ════════════════════════════════════════════════════════
package com.nexacity.app.service;

import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import androidx.core.app.NotificationCompat;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.nexacity.app.MainActivity;
import com.nexacity.app.NexaCityApp;
import com.nexacity.app.R;
import com.nexacity.app.db.NexaCityDatabase;
import com.nexacity.app.db.entity.NotificationEntity;
import com.nexacity.app.utils.SessionManager;
import java.util.Map;

public class NexaFcmService extends FirebaseMessagingService {

    @Override
    public void onMessageReceived(RemoteMessage message) {
        String title   = message.getNotification() != null ? message.getNotification().getTitle() : "NexaCity";
        String body    = message.getNotification() != null ? message.getNotification().getBody()  : "";
        Map<String, String> data = message.getData();

        String type     = data.getOrDefault("type", "SYSTEM");
        String deepLink = data.getOrDefault("deepLink", "");

        // Save to Room
        new Thread(() -> {
            long uid = SessionManager.get(this).getUserId();
            if (uid == -1) return;
            NotificationEntity n = new NotificationEntity();
            n.userId = uid; n.title = title; n.body = body;
            n.type = type; n.deepLink = deepLink; n.isRead = false;
            n.createdAt = System.currentTimeMillis();
            NexaCityDatabase.get(this).notificationDao().insert(n);
        }).start();

        // Show system notification
        showNotification(title, body, type, deepLink);
    }

    @Override
    public void onNewToken(String token) {
        // TODO: send token to server via API
    }

    private void showNotification(String title, String body, String type, String deepLink) {
        String channel = channelForType(type);

        Intent intent = new Intent(this, MainActivity.class);
        if (!deepLink.isEmpty()) intent.setData(android.net.Uri.parse(deepLink));
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

        PendingIntent pi = PendingIntent.getActivity(this, 0, intent,
            PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, channel)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(new NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pi);

        NotificationManager nm = getSystemService(NotificationManager.class);
        nm.notify((int) System.currentTimeMillis(), builder.build());
    }

    private String channelForType(String type) {
        switch (type) {
            case "ORDER":  case "TAXI": return NexaCityApp.CH_TAXI;
            case "CHAT":               return NexaCityApp.CH_CHAT;
            case "PROMO":              return NexaCityApp.CH_PROMO;
            case "SOCIAL":             return NexaCityApp.CH_SOCIAL;
            default:                   return NexaCityApp.CH_ORDERS;
        }
    }
}

// ════════════════════════════════════════════════════════
