// ════════════════════════════════════════════════════════════
// NexaCityApp.java
// ════════════════════════════════════════════════════════════
package com.nexacity.app;

import android.app.*;
import android.os.Build;
import com.google.firebase.FirebaseApp;

public class NexaCityApp extends Application {

    public static final String CH_ORDERS = "orders";
    public static final String CH_TAXI   = "taxi";
    public static final String CH_CHAT   = "chat";
    public static final String CH_PROMO  = "promo";
    public static final String CH_SOCIAL = "social";

    private static NexaCityApp instance;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        FirebaseApp.initializeApp(this);
        createChannels();
    }

    public static NexaCityApp get() { return instance; }

    private void createChannels() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
        NotificationManager nm = getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel(CH_ORDERS, "Заказы",      NotificationManager.IMPORTANCE_HIGH));
        nm.createNotificationChannel(new NotificationChannel(CH_TAXI,   "Такси",       NotificationManager.IMPORTANCE_HIGH));
        nm.createNotificationChannel(new NotificationChannel(CH_CHAT,   "Сообщения",   NotificationManager.IMPORTANCE_HIGH));
        nm.createNotificationChannel(new NotificationChannel(CH_PROMO,  "Акции",       NotificationManager.IMPORTANCE_DEFAULT));
        nm.createNotificationChannel(new NotificationChannel(CH_SOCIAL, "Соцсеть",    NotificationManager.IMPORTANCE_DEFAULT));
    }
}
