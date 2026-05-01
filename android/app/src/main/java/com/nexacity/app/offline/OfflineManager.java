package com.nexacity.app.offline;
import android.content.Context;
public class OfflineManager {
    private static volatile OfflineManager INSTANCE;
    private final Context ctx;
    private OfflineManager(Context ctx) { this.ctx = ctx; }
    public static OfflineManager get(Context ctx) {
        if (INSTANCE == null) synchronized (OfflineManager.class) {
            if (INSTANCE == null) INSTANCE = new OfflineManager(ctx.getApplicationContext());
        }
        return INSTANCE;
    }
}