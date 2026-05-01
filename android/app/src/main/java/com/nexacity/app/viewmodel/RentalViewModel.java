package com.nexacity.app.viewmodel;
import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.*;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.model.*;
import com.nexacity.app.utils.Resource;
import retrofit2.*;
public class RentalViewModel extends AndroidViewModel {
    private final MutableLiveData<Resource<PagedResult<RentalModel>>> rentals = new MutableLiveData<>();
    private final MutableLiveData<Resource<RentalModel>> detail = new MutableLiveData<>();
    private final MutableLiveData<Resource<BookingModel>> booking = new MutableLiveData<>();
    public RentalViewModel(@NonNull Application app) { super(app); }
    public void loadRentals(String type, String period, Double min, Double max, int page) {
        rentals.setValue(Resource.loading());
        RetrofitClient.api().getRentals(type, period, min, max, page).enqueue(new Callback<ApiResponse<PagedResult<RentalModel>>>() {
            @Override public void onResponse(Call<ApiResponse<PagedResult<RentalModel>>> c, Response<ApiResponse<PagedResult<RentalModel>>> r) {
                if (r.isSuccessful() && r.body() != null) rentals.postValue(Resource.success(r.body().data));
                else rentals.postValue(Resource.error("Ошибка"));
            }
            @Override public void onFailure(Call<ApiResponse<PagedResult<RentalModel>>> c, Throwable t) { rentals.postValue(Resource.error(t.getMessage())); }
        });
    }
    public void loadDetail(long id) {
        detail.setValue(Resource.loading());
        RetrofitClient.api().getRental(id).enqueue(new Callback<ApiResponse<RentalModel>>() {
            @Override public void onResponse(Call<ApiResponse<RentalModel>> c, Response<ApiResponse<RentalModel>> r) {
                if (r.isSuccessful() && r.body() != null) detail.postValue(Resource.success(r.body().data));
                else detail.postValue(Resource.error("Ошибка"));
            }
            @Override public void onFailure(Call<ApiResponse<RentalModel>> c, Throwable t) { detail.postValue(Resource.error(t.getMessage())); }
        });
    }
    public void book(long rentalId, RentalBookingRequest req) {
        booking.setValue(Resource.loading());
        RetrofitClient.api().bookRental(rentalId, req).enqueue(new Callback<ApiResponse<BookingModel>>() {
            @Override public void onResponse(Call<ApiResponse<BookingModel>> c, Response<ApiResponse<BookingModel>> r) {
                if (r.isSuccessful() && r.body() != null) booking.postValue(Resource.success(r.body().data));
                else booking.postValue(Resource.error("Ошибка"));
            }
            @Override public void onFailure(Call<ApiResponse<BookingModel>> c, Throwable t) { booking.postValue(Resource.error(t.getMessage())); }
        });
    }
    public LiveData<Resource<PagedResult<RentalModel>>> getRentals() { return rentals; }
    public LiveData<Resource<RentalModel>> getDetail() { return detail; }
    public LiveData<Resource<BookingModel>> getBooking() { return booking; }
}