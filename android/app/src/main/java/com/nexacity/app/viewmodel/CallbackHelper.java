package com.nexacity.app.viewmodel;
import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.*;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.db.NexaCityDatabase;
import com.nexacity.app.model.*;
import com.nexacity.app.utils.Resource;
import com.nexacity.app.utils.SessionManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.util.List;

public class CallbackHelper {

    static <T> Callback<ApiResponse<T>> cb(MutableLiveData<Resource<T>> liveData) {
        return new Callback<ApiResponse<T>>() {
            @Override public void onResponse(Call<ApiResponse<T>> c, Response<ApiResponse<T>> r) {
                if (r.isSuccessful() && r.body() != null && r.body().success)
                    liveData.postValue(Resource.success(r.body().data));
                else
                    liveData.postValue(Resource.error(
                        r.body() != null ? r.body().message : "Ошибка сервера"));
            }
            @Override public void onFailure(Call<ApiResponse<T>> c, Throwable t) {
                liveData.postValue(Resource.error("Нет соединения: " + t.getMessage()));
            }
        };
    }

    static Callback<Void> noopCb() {
        return new Callback<Void>() {
            @Override public void onResponse(Call<Void> c, Response<Void> r) {}
            @Override public void onFailure(Call<Void> c, Throwable t) {}
        };
    }
}
