package com.nexacity.app.viewmodel;
import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.*;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.db.NexaCityDatabase;
import com.nexacity.app.model.*;
import com.nexacity.app.utils.Resource;
import retrofit2.*;
import java.util.List;
public class AdminViewModel extends AndroidViewModel {
    private final NexaCityDatabase db;
    private final MutableLiveData<Resource<AdminStats>> stats = new MutableLiveData<>();
    private final MutableLiveData<Resource<List<OrderModel>>> orders = new MutableLiveData<>();
    private final MutableLiveData<Resource<List<UserModel>>> users = new MutableLiveData<>();
    public AdminViewModel(@NonNull Application app) {
        super(app);
        db = NexaCityDatabase.get(app);
    }
    public void loadStats() {
        stats.setValue(Resource.loading());
        RetrofitClient.api().getAdminStats().enqueue(new Callback<ApiResponse<AdminStats>>() {
            @Override public void onResponse(Call<ApiResponse<AdminStats>> c, Response<ApiResponse<AdminStats>> r) {
                if (r.isSuccessful() && r.body() != null) stats.postValue(Resource.success(r.body().data));
                else stats.postValue(Resource.error("Ошибка"));
            }
            @Override public void onFailure(Call<ApiResponse<AdminStats>> c, Throwable t) {
                stats.postValue(Resource.error(t.getMessage()));
            }
        });
    }
    public void loadDetailedStats() { loadStats(); }
    public void loadOrders(String status, int page) {
        orders.setValue(Resource.loading());
        RetrofitClient.api().getAdminOrders(status, page, 20).enqueue(new Callback<ApiResponse<PagedResult<OrderModel>>>() {
            @Override public void onResponse(Call<ApiResponse<PagedResult<OrderModel>>> c, Response<ApiResponse<PagedResult<OrderModel>>> r) {
                if (r.isSuccessful() && r.body() != null && r.body().data != null)
                    orders.postValue(Resource.success(r.body().data.items));
                else orders.postValue(Resource.error("Ошибка"));
            }
            @Override public void onFailure(Call<ApiResponse<PagedResult<OrderModel>>> c, Throwable t) {
                orders.postValue(Resource.error(t.getMessage()));
            }
        });
    }
    public void loadUsers(String query, String role, int page) {
        users.setValue(Resource.loading());
        RetrofitClient.api().getAdminUsers(query, role, page, 20).enqueue(new Callback<ApiResponse<PagedResult<UserModel>>>() {
            @Override public void onResponse(Call<ApiResponse<PagedResult<UserModel>>> c, Response<ApiResponse<PagedResult<UserModel>>> r) {
                if (r.isSuccessful() && r.body() != null && r.body().data != null)
                    users.postValue(Resource.success(r.body().data.items));
                else users.postValue(Resource.error("Ошибка"));
            }
            @Override public void onFailure(Call<ApiResponse<PagedResult<UserModel>>> c, Throwable t) {
                users.postValue(Resource.error(t.getMessage()));
            }
        });
    }
    public void updateOrderStatus(long orderId, String status) {
        RetrofitClient.api().updateCourierOrderStatus(orderId, status)
            .enqueue(new Callback<ApiResponse<OrderModel>>() {
                @Override public void onResponse(Call<ApiResponse<OrderModel>> c, Response<ApiResponse<OrderModel>> r) { loadOrders(null, 1); }
                @Override public void onFailure(Call<ApiResponse<OrderModel>> c, Throwable t) {}
            });
    }
    public void banUser(long id) {
        RetrofitClient.api().banUser(id).enqueue(new Callback<ApiResponse<Void>>() {
            @Override public void onResponse(Call<ApiResponse<Void>> c, Response<ApiResponse<Void>> r) {
                new Thread(() -> db.userDao().setBanned(id, true)).start();
            }
            @Override public void onFailure(Call<ApiResponse<Void>> c, Throwable t) {}
        });
    }
    public LiveData<Resource<AdminStats>> getStats() { return stats; }
    public LiveData<Resource<List<OrderModel>>> getOrders() { return orders; }
    public LiveData<Resource<List<UserModel>>> getUsers() { return users; }
    public LiveData<Integer> getPendingCount() { return db.orderDao().getPending(); }
    public LiveData<Integer> getTotalUsers() { return db.userDao().getTotal(); }
}