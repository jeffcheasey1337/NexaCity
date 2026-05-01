package com.nexacity.app.viewmodel;
import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.*;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.model.*;
import com.nexacity.app.utils.Resource;
import retrofit2.*;
import java.util.List;
public class SocialViewModel extends AndroidViewModel {
    private final MutableLiveData<Resource<PagedResult<PostModel>>> feed = new MutableLiveData<>();
    private final MutableLiveData<Resource<PostModel>> post = new MutableLiveData<>();
    private final MutableLiveData<Resource<List<StoryPreview>>> stories = new MutableLiveData<>();
    public SocialViewModel(@NonNull Application app) { super(app); }
    public void loadFeed(int page) {
        feed.setValue(Resource.loading());
        RetrofitClient.api().getPosts(page, 20).enqueue(new Callback<ApiResponse<PagedResult<PostModel>>>() {
            @Override public void onResponse(Call<ApiResponse<PagedResult<PostModel>>> c, Response<ApiResponse<PagedResult<PostModel>>> r) {
                if (r.isSuccessful() && r.body() != null) feed.postValue(Resource.success(r.body().data));
                else feed.postValue(Resource.error("Ошибка"));
            }
            @Override public void onFailure(Call<ApiResponse<PagedResult<PostModel>>> c, Throwable t) { feed.postValue(Resource.error(t.getMessage())); }
        });
    }
    public void likePost(long postId) {
        RetrofitClient.api().likePost(postId).enqueue(new Callback<ApiResponse<Void>>() {
            @Override public void onResponse(Call<ApiResponse<Void>> c, Response<ApiResponse<Void>> r) {}
            @Override public void onFailure(Call<ApiResponse<Void>> c, Throwable t) {}
        });
    }
    public void loadStories() {
        RetrofitClient.api().getStoriesFeed().enqueue(new Callback<ApiResponse<List<StoryPreview>>>() {
            @Override public void onResponse(Call<ApiResponse<List<StoryPreview>>> c, Response<ApiResponse<List<StoryPreview>>> r) {
                if (r.isSuccessful() && r.body() != null) stories.postValue(Resource.success(r.body().data));
            }
            @Override public void onFailure(Call<ApiResponse<List<StoryPreview>>> c, Throwable t) {}
        });
    }
    public LiveData<Resource<PagedResult<PostModel>>> getFeed() { return feed; }
    public LiveData<Resource<List<StoryPreview>>> getStories() { return stories; }
}