package com.nexacity.app.viewmodel;
import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.*;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.model.*;
import com.nexacity.app.utils.Resource;
import retrofit2.*;
import java.util.List;
public class EventsViewModel extends AndroidViewModel {
    private final MutableLiveData<Resource<List<EventModel>>> events = new MutableLiveData<>();
    private final MutableLiveData<Resource<EventModel>> detail = new MutableLiveData<>();
    private final MutableLiveData<Resource<TicketModel>> ticket = new MutableLiveData<>();
    public EventsViewModel(@NonNull Application app) { super(app); }
    public void loadEvents(String type) {
        events.setValue(Resource.loading());
        RetrofitClient.api().getEvents(type, null, null).enqueue(new Callback<ApiResponse<List<EventModel>>>() {
            @Override public void onResponse(Call<ApiResponse<List<EventModel>>> c, Response<ApiResponse<List<EventModel>>> r) {
                if (r.isSuccessful() && r.body() != null) events.postValue(Resource.success(r.body().data));
                else events.postValue(Resource.error("Ошибка"));
            }
            @Override public void onFailure(Call<ApiResponse<List<EventModel>>> c, Throwable t) {
                events.postValue(Resource.error(t.getMessage()));
            }
        });
    }
    public void loadFeatured() { loadEvents(null); }
    public void loadDetail(long id) {
        detail.setValue(Resource.loading());
        RetrofitClient.api().getEvent(id).enqueue(new Callback<ApiResponse<EventModel>>() {
            @Override public void onResponse(Call<ApiResponse<EventModel>> c, Response<ApiResponse<EventModel>> r) {
                if (r.isSuccessful() && r.body() != null) detail.postValue(Resource.success(r.body().data));
                else detail.postValue(Resource.error("Ошибка"));
            }
            @Override public void onFailure(Call<ApiResponse<EventModel>> c, Throwable t) {
                detail.postValue(Resource.error(t.getMessage()));
            }
        });
    }
    public void buyTicket(long eventId, BuyTicketRequest req) {
        ticket.setValue(Resource.loading());
        RetrofitClient.api().buyTicket(eventId, req).enqueue(new Callback<ApiResponse<TicketModel>>() {
            @Override public void onResponse(Call<ApiResponse<TicketModel>> c, Response<ApiResponse<TicketModel>> r) {
                if (r.isSuccessful() && r.body() != null) ticket.postValue(Resource.success(r.body().data));
                else ticket.postValue(Resource.error("Ошибка"));
            }
            @Override public void onFailure(Call<ApiResponse<TicketModel>> c, Throwable t) {
                ticket.postValue(Resource.error(t.getMessage()));
            }
        });
    }
    public LiveData<Resource<List<EventModel>>> getEvents() { return events; }
    public LiveData<Resource<EventModel>> getDetail() { return detail; }
    public LiveData<Resource<TicketModel>> getTicket() { return ticket; }
}