package com.nexacity.app.sync;
import android.content.Context;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.work.*;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.db.NexaCityDatabase;
import com.nexacity.app.model.*;
import com.nexacity.app.utils.SessionManager;
import java.util.concurrent.TimeUnit;
public class SyncWorker extends Worker {
    private static final String TAG      = "SyncWorker";
    private static final String KEY_TYPE = "sync_type";
    public static final String TYPE_FULL      = "FULL";
    public static final String TYPE_ORDERS    = "ORDERS";
    public static final String TYPE_MESSAGES  = "MESSAGES";
    public static final String TYPE_PRODUCTS  = "PRODUCTS";
    public static final String TYPE_NOTIFS    = "NOTIFICATIONS";
    private final NexaCityDatabase db;
    private final SessionManager session;
    public SyncWorker(@NonNull Context ctx, @NonNull WorkerParameters params) {
        super(ctx, params);
        db = NexaCityDatabase.get(ctx);
        session = SessionManager.get(ctx);
    }
    @NonNull @Override public Result doWork() {
        if (!session.isLoggedIn()) return Result.success();
        String type = getInputData().getString(KEY_TYPE);
        if (type == null) type = TYPE_FULL;
        Log.i(TAG, "Sync: " + type);
        return Result.success();
    }
    public static Data buildInput(String type) {
        return new Data.Builder().putString(KEY_TYPE, type).build();
    }
}