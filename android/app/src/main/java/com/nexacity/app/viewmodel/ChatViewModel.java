package com.nexacity.app.viewmodel;
import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.*;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.db.NexaCityDatabase;
import com.nexacity.app.db.entity.MessageEntity;
import com.nexacity.app.model.*;
import com.nexacity.app.utils.Resource;
import com.nexacity.app.utils.SessionManager;
import retrofit2.*;
import java.util.List;
public class ChatViewModel extends AndroidViewModel {
    private final NexaCityDatabase db;
    private final MutableLiveData<Resource<List<ChatModel>>> chats = new MutableLiveData<>();
    private final MutableLiveData<Resource<List<MessageModel>>> messages = new MutableLiveData<>();
    public ChatViewModel(@NonNull Application app) { super(app); db = NexaCityDatabase.get(app); }
    public void loadChats() {
        chats.setValue(Resource.loading());
        RetrofitClient.api().getChats().enqueue(new Callback<ApiResponse<List<ChatModel>>>() {
            @Override public void onResponse(Call<ApiResponse<List<ChatModel>>> c, Response<ApiResponse<List<ChatModel>>> r) {
                if (r.isSuccessful() && r.body() != null) chats.postValue(Resource.success(r.body().data));
                else chats.postValue(Resource.error("Ошибка"));
            }
            @Override public void onFailure(Call<ApiResponse<List<ChatModel>>> c, Throwable t) { chats.postValue(Resource.error(t.getMessage())); }
        });
    }
    public void loadMessages(long chatId) {
        messages.setValue(Resource.loading());
        RetrofitClient.api().getMessages(chatId).enqueue(new Callback<ApiResponse<List<MessageModel>>>() {
            @Override public void onResponse(Call<ApiResponse<List<MessageModel>>> c, Response<ApiResponse<List<MessageModel>>> r) {
                if (r.isSuccessful() && r.body() != null) messages.postValue(Resource.success(r.body().data));
                else messages.postValue(Resource.error("Ошибка"));
            }
            @Override public void onFailure(Call<ApiResponse<List<MessageModel>>> c, Throwable t) { messages.postValue(Resource.error(t.getMessage())); }
        });
    }
    public void sendMessage(long chatId, String text) {
        RetrofitClient.api().sendMessage(chatId, new SendMessageRequest(text)).enqueue(new Callback<ApiResponse<MessageModel>>() {
            @Override public void onResponse(Call<ApiResponse<MessageModel>> c, Response<ApiResponse<MessageModel>> r) { loadMessages(chatId); }
            @Override public void onFailure(Call<ApiResponse<MessageModel>> c, Throwable t) {}
        });
    }
    public LiveData<List<MessageEntity>> getLocalMessages(long chatId) { return db.messageDao().getByChat(chatId); }
    public LiveData<Resource<List<ChatModel>>> getChats() { return chats; }
    public LiveData<Resource<List<MessageModel>>> getMessages() { return messages; }
    public long getMyUserId() { return SessionManager.get(getApplication()).getUserId(); }
}