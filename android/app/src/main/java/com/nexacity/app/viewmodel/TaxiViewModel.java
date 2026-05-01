package com.nexacity.app.viewmodel;
import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.*;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.model.*;
import com.nexacity.app.utils.Resource;
import retrofit2.*;
import java.util.List;
public class TaxiViewModel extends AndroidViewModel {
    private final MutableLiveData<Resource<TaxiEstimate>> estimate = new MutableLiveData<>();
    private final MutableLiveData<Resource<TaxiRide>> activeRide = new MutableLiveData<>();
    private final MutableLiveData<Resource<List<DriverModel>>> nearbyDrivers = new MutableLiveData<>();
    private final MutableLiveData<Resource<List<TaxiRide>>> history = new MutableLiveData<>();
    private String selectedClass = "ECONOMY";
    public TaxiViewModel(@NonNull Application app) { super(app); }
    public void estimateRide(double fromLat, double fromLng, double toLat, double toLng) {
        estimate.setValue(Resource.loading());
        RideEstimateRequest req = new RideEstimateRequest();
        req.fromLat = fromLat; req.fromLng = fromLng; req.toLat = toLat; req.toLng = toLng;
        RetrofitClient.api().estimateRide(req).enqueue(new Callback<ApiResponse<TaxiEstimate>>() {
            @Override public void onResponse(Call<ApiResponse<TaxiEstimate>> c, Response<ApiResponse<TaxiEstimate>> r) {
                if (r.isSuccessful() && r.body() != null) estimate.postValue(Resource.success(r.body().data));
                else estimate.postValue(Resource.error("Ошибка"));
            }
            @Override public void onFailure(Call<ApiResponse<TaxiEstimate>> c, Throwable t) { estimate.postValue(Resource.error(t.getMessage())); }
        });
    }
    public void bookRide(BookRideRequest req) {
        activeRide.setValue(Resource.loading());
        RetrofitClient.api().bookRide(req).enqueue(new Callback<ApiResponse<TaxiRide>>() {
            @Override public void onResponse(Call<ApiResponse<TaxiRide>> c, Response<ApiResponse<TaxiRide>> r) {
                if (r.isSuccessful() && r.body() != null) activeRide.postValue(Resource.success(r.body().data));
                else activeRide.postValue(Resource.error("Ошибка"));
            }
            @Override public void onFailure(Call<ApiResponse<TaxiRide>> c, Throwable t) { activeRide.postValue(Resource.error(t.getMessage())); }
        });
    }
    public void loadNearbyDrivers(double lat, double lng) {
        RetrofitClient.api().getNearbyDrivers(lat, lng).enqueue(new Callback<ApiResponse<List<DriverModel>>>() {
            @Override public void onResponse(Call<ApiResponse<List<DriverModel>>> c, Response<ApiResponse<List<DriverModel>>> r) {
                if (r.isSuccessful() && r.body() != null) nearbyDrivers.postValue(Resource.success(r.body().data));
            }
            @Override public void onFailure(Call<ApiResponse<List<DriverModel>>> c, Throwable t) {}
        });
    }
    public void setClass(String cls) { selectedClass = cls; }
    public String getSelectedClass() { return selectedClass; }
    public LiveData<Resource<TaxiEstimate>> getEstimate() { return estimate; }
    public LiveData<Resource<TaxiRide>> getActiveRide() { return activeRide; }
    public LiveData<Resource<List<DriverModel>>> getNearbyDrivers() { return nearbyDrivers; }
}