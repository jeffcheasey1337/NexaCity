// ════════════════════════════════════════════════════════
// DriverViewModel.java
// ════════════════════════════════════════════════════════
package com.nexacity.app.driver;

import android.app.Application;
import android.location.*;
import android.os.Looper;
import androidx.annotation.NonNull;
import androidx.lifecycle.*;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.model.*;
import com.nexacity.app.utils.Resource;
import com.nexacity.app.utils.SessionManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.util.List;

public class DriverViewModel extends AndroidViewModel {

    private final MutableLiveData<Resource<List<OrderModel>>> activeOrders = new MutableLiveData<>();
    private final MutableLiveData<Resource<TaxiRide>>        activeRide    = new MutableLiveData<>();
    private final MutableLiveData<DriverStats>               stats         = new MutableLiveData<>();
    private final MutableLiveData<Boolean>                   isDuty        = new MutableLiveData<>(false);
    private final MutableLiveData<android.location.Location> location      = new MutableLiveData<>();

    private final FusedLocationProviderClient fusedClient;
    private LocationCallback locationCallback;
    private final String role;

    public DriverViewModel(@NonNull Application app) {
        super(app);
        fusedClient = LocationServices.getFusedLocationProviderClient(app);
        role = SessionManager.get(app).getRole();
    }

    // ── GPS трекинг ───────────────────────────────────────
    @android.annotation.SuppressLint("MissingPermission")
    public void startLocationTracking() {
        LocationRequest req = new LocationRequest.Builder(5000) // 5 сек
            .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
            .setMinUpdateIntervalMillis(3000)
            .setMaxUpdateDelayMillis(10000)
            .build();

        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult result) {
                android.location.Location loc = result.getLastLocation();
                if (loc != null) {
                    location.postValue(loc);
                    // Отправить координаты на сервер
                    sendLocationToServer(loc.getLatitude(), loc.getLongitude());
                }
            }
        };
        fusedClient.requestLocationUpdates(req, locationCallback, Looper.getMainLooper());
    }

    public void stopLocationTracking() {
        if (locationCallback != null) {
            fusedClient.removeLocationUpdates(locationCallback);
            locationCallback = null;
        }
    }

    private void sendLocationToServer(double lat, double lng) {
        LocationUpdateRequest req = new LocationUpdateRequest();
        req.lat = lat; req.lng = lng;
        req.timestamp = System.currentTimeMillis();

        RetrofitClient.api().updateDriverLocation(req).enqueue(new Callback<Void>() {
            @Override public void onResponse(Call<Void> c, Response<Void> r) {}
            @Override public void onFailure(Call<Void> c, Throwable t) {}
        });
    }

    // ── Загрузка активных заказов/поездки ────────────────
    public void loadActiveOrders() {
        activeOrders.setValue(Resource.loading());
        if ("COURIER".equals(role)) {
            RetrofitClient.api().getCourierOrders("DELIVERING,CONFIRMED")
                .enqueue(new Callback<ApiResponse<List<OrderModel>>>() {
                    @Override public void onResponse(Call<ApiResponse<List<OrderModel>>> c,
                                                      Response<ApiResponse<List<OrderModel>>> r) {
                        if (r.isSuccessful() && r.body() != null && r.body().success) {
                            activeOrders.postValue(Resource.success(r.body().data));
                        } else {
                            activeOrders.postValue(Resource.error("Ошибка загрузки"));
                        }
                    }
                    @Override public void onFailure(Call<ApiResponse<List<OrderModel>>> c, Throwable t) {
                        activeOrders.postValue(Resource.error(t.getMessage()));
                    }
                });
        } else if ("DRIVER".equals(role)) {
            RetrofitClient.api().getDriverActiveRide()
                .enqueue(new Callback<ApiResponse<TaxiRide>>() {
                    @Override public void onResponse(Call<ApiResponse<TaxiRide>> c,
                                                      Response<ApiResponse<TaxiRide>> r) {
                        if (r.isSuccessful() && r.body() != null && r.body().success) {
                            activeRide.postValue(Resource.success(r.body().data));
                        } else {
                            activeRide.postValue(Resource.error("Нет активных поездок"));
                        }
                    }
                    @Override public void onFailure(Call<ApiResponse<TaxiRide>> c, Throwable t) {
                        activeRide.postValue(Resource.error(t.getMessage()));
                    }
                });
        }
    }

    // ── Смена статуса заказа / поездки ───────────────────
    public void updateOrderStatus(long orderId, String status) {
        RetrofitClient.api().updateCourierOrderStatus(orderId, status)
            .enqueue(new Callback<ApiResponse<OrderModel>>() {
                @Override public void onResponse(Call<ApiResponse<OrderModel>> c,
                                                  Response<ApiResponse<OrderModel>> r) {
                    loadActiveOrders(); // обновить список
                }
                @Override public void onFailure(Call<ApiResponse<OrderModel>> c, Throwable t) {}
            });
    }

    public void updateRideStatus(long rideId, String status) {
        RetrofitClient.api().updateRideStatus(rideId, new StatusRequest(status))
            .enqueue(new Callback<ApiResponse<TaxiRide>>() {
                @Override public void onResponse(Call<ApiResponse<TaxiRide>> c,
                                                  Response<ApiResponse<TaxiRide>> r) {
                    if (r.isSuccessful() && r.body() != null) {
                        activeRide.postValue(Resource.success(r.body().data));
                    }
                }
                @Override public void onFailure(Call<ApiResponse<TaxiRide>> c, Throwable t) {}
            });
    }

    // ── На смену / Конец смены ────────────────────────────
    public void toggleDuty(boolean onDuty) {
        isDuty.setValue(onDuty);
        RetrofitClient.api().setDriverDuty(onDuty)
            .enqueue(new Callback<Void>() {
                @Override public void onResponse(Call<Void> c, Response<Void> r) {
                    if (onDuty) {
                        startLocationTracking();
                        loadActiveOrders();
                    } else {
                        stopLocationTracking();
                    }
                }
                @Override public void onFailure(Call<Void> c, Throwable t) {}
            });
    }

    // ── Статистика за день ────────────────────────────────
    public void loadStats() {
        RetrofitClient.api().getDriverStats("today")
            .enqueue(new Callback<ApiResponse<DriverStats>>() {
                @Override public void onResponse(Call<ApiResponse<DriverStats>> c,
                                                  Response<ApiResponse<DriverStats>> r) {
                    if (r.isSuccessful() && r.body() != null && r.body().success) {
                        stats.postValue(r.body().data);
                    }
                }
                @Override public void onFailure(Call<ApiResponse<DriverStats>> c, Throwable t) {}
            });
    }

    public LiveData<Resource<List<OrderModel>>> getActiveOrders() { return activeOrders; }
    public LiveData<Resource<TaxiRide>>         getActiveRide()   { return activeRide; }
    public LiveData<DriverStats>                getStats()        { return stats; }
    public LiveData<Boolean>                    getIsDuty()       { return isDuty; }
    public LiveData<android.location.Location>  getLocation()     { return location; }
    public String                               getRole()         { return role; }

    @Override protected void onCleared() { stopLocationTracking(); }

    public static class DriverStats {
        public int ordersCompleted;
        public double earningsToday;
        public double ratingToday;
        public double distanceKm;
        public int ridesCompleted;
    }
}

// ════════════════════════════════════════════════════════
