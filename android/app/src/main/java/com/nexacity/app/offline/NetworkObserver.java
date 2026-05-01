// ════════════════════════════════════════════════════════
// NetworkObserver.java — отслеживание online/offline
// ════════════════════════════════════════════════════════
package com.nexacity.app.offline;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;

import android.content.Context;
import android.net.*;
import androidx.lifecycle.*;
import java.util.concurrent.Executors;

public class NetworkObserver {

    private static volatile NetworkObserver INSTANCE;
    private final ConnectivityManager connectivityManager;
    private final MutableLiveData<Boolean> isOnline = new MutableLiveData<>(true);
    private ConnectivityManager.NetworkCallback networkCallback;

    private NetworkObserver(Context ctx) {
        connectivityManager = (ConnectivityManager)
            ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
    }

    public static NetworkObserver get(Context ctx) {
        if (INSTANCE == null) synchronized (NetworkObserver.class) {
            if (INSTANCE == null) INSTANCE = new NetworkObserver(ctx.getApplicationContext());
        }
        return INSTANCE;
    }

    public void startObserving() {
        NetworkRequest request = new NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            .build();

        networkCallback = new ConnectivityManager.NetworkCallback() {
            @Override public void onAvailable(Network network) {
                isOnline.postValue(true);
            }
            @Override public void onLost(Network network) {
                // Проверяем не подключён ли к другой сети
                NetworkCapabilities caps = connectivityManager
                    .getNetworkCapabilities(connectivityManager.getActiveNetwork());
                if (caps == null || !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
                    isOnline.postValue(false);
                }
            }
        };
        connectivityManager.registerNetworkCallback(request, networkCallback);

        // Начальное состояние
        isOnline.postValue(isConnected());
    }

    public void stopObserving() {
        if (networkCallback != null) {
            try { connectivityManager.unregisterNetworkCallback(networkCallback); }
            catch (Exception ignored) {}
            networkCallback = null;
        }
    }

    public LiveData<Boolean> getIsOnline() { return isOnline; }

    public boolean isConnected() {
        NetworkCapabilities caps = connectivityManager
            .getNetworkCapabilities(connectivityManager.getActiveNetwork());
        return caps != null
            && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
    }
}

// ════════════════════════════════════════════════════════
