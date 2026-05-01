package com.nexacity.app.viewmodel;
import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.*;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.model.*;
import com.nexacity.app.utils.Resource;
import com.nexacity.app.utils.SessionManager;
import retrofit2.*;
import java.util.List;
public class ProfileViewModel extends AndroidViewModel {
    private final MutableLiveData<Resource<UserModel>> profile = new MutableLiveData<>();
    private final MutableLiveData<Resource<List<PostModel>>> posts = new MutableLiveData<>();
    public ProfileViewModel(@NonNull Application app) { super(app); }
    public void loadProfile() {
        profile.setValue(Resource.loading());
        RetrofitClient.api().getMe().enqueue(new Callback<ApiResponse<UserModel>>() {
            @Override public void onResponse(Call<ApiResponse<UserModel>> c, Response<ApiResponse<UserModel>> r) {
                if (r.isSuccessful() && r.body() != null) profile.postValue(Resource.success(r.body().data));
                else profile.postValue(Resource.error("Ошибка"));
            }
            @Override public void onFailure(Call<ApiResponse<UserModel>> c, Throwable t) { profile.postValue(Resource.error(t.getMessage())); }
        });
    }
    public void loadPosts() {
        RetrofitClient.api().getPosts(1, 20).enqueue(new Callback<ApiResponse<PagedResult<PostModel>>>() {
            @Override public void onResponse(Call<ApiResponse<PagedResult<PostModel>>> c, Response<ApiResponse<PagedResult<PostModel>>> r) {
                if (r.isSuccessful() && r.body() != null && r.body().data != null)
                    posts.postValue(Resource.success(r.body().data.items));
            }
            @Override public void onFailure(Call<ApiResponse<PagedResult<PostModel>>> c, Throwable t) {}
        });
    }
    public void updateProfile(UpdateProfileRequest req) {
        RetrofitClient.api().updateProfile(req).enqueue(new Callback<ApiResponse<UserModel>>() {
            @Override public void onResponse(Call<ApiResponse<UserModel>> c, Response<ApiResponse<UserModel>> r) {
                if (r.isSuccessful() && r.body() != null) profile.postValue(Resource.success(r.body().data));
            }
            @Override public void onFailure(Call<ApiResponse<UserModel>> c, Throwable t) {}
        });
    }
    public LiveData<Resource<UserModel>> getProfile() { return profile; }
    public LiveData<Resource<List<PostModel>>> getPosts() { return posts; }
    public long getMyUserId() { return SessionManager.get(getApplication()).getUserId(); }
}