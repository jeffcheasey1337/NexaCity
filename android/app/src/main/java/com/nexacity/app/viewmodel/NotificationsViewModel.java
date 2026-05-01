package com.nexacity.app.viewmodel;
import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.*;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.db.NexaCityDatabase;
import com.nexacity.app.db.entity.NotificationEntity;
import com.nexacity.app.model.*;
import com.nexacity.app.utils.Resource;
import com.nexacity.app.utils.SessionManager;
import retrofit2.*;
import java.util.List;
public class NotificationsViewModel extends AndroidViewModel {
    private final NexaCityDatabase db;
    private final MutableLiveData<Resource<List<NotificationModel>>> notifications = new MutableLiveData<>();
    public NotificationsViewModel(@NonNull Application app) {
        super(app);
        db = NexaCityDatabase.get(app);
    }
    public void load() {
        notifications.setValue(Resource.loading());
        RetrofitClient.api().getNotifications(1, 50).enqueue(new Callback<ApiResponse<List<NotificationModel>>>() {
            @Override public void onResponse(Call<ApiResponse<List<NotificationModel>>> c, Response<ApiResponse<List<NotificationModel>>> r) {
                if (r.isSuccessful() && r.body() != null) notifications.postValue(Resource.success(r.body().data));
                else notifications.postValue(Resource.error("Ошибка"));
            }
            @Override public void onFailure(Call<ApiResponse<List<NotificationModel>>> c, Throwable t) {
                notifications.postValue(Resource.error(t.getMessage()));
            }
        });
    }
    public void markAllRead() {
        RetrofitClient.api().markAllRead().enqueue(new Callback<Void>() {
            @Override public void onResponse(Call<Void> c, Response<Void> r) {
                long uid = SessionManager.get(getApplication()).getUserId();
                new Thread(() -> db.notificationDao().markAllRead(uid)).start();
            }
            @Override public void onFailure(Call<Void> c, Throwable t) {}
        });
    }
    public LiveData<Resource<List<NotificationModel>>> getNotifications() { return notifications; }
    public LiveData<Integer> getUnreadCount() {
        return db.notificationDao().getUnreadCount(SessionManager.get(getApplication()).getUserId());
    }
}