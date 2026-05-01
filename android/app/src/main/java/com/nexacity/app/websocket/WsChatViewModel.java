package com.nexacity.app.websocket;
import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.*;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.model.*;
import com.nexacity.app.utils.Resource;
import com.nexacity.app.utils.SessionManager;
import retrofit2.*;
import java.util.List;
public class WsChatViewModel extends AndroidViewModel {
    private final MutableLiveData<Resource<List<MessageModel>>> messages = new MutableLiveData<>();
    private final MutableLiveData<NexaWebSocketClient.WsMessage> newMessage = new MutableLiveData<>();
    private long chatId;
    public WsChatViewModel(@NonNull Application app) { super(app); }
    public void init(long chatId) {
        this.chatId = chatId;
        loadMessages();
    }
    public void loadMessages() {
        messages.setValue(Resource.loading());
        RetrofitClient.api().getMessages(chatId).enqueue(new Callback<ApiResponse<List<MessageModel>>>() {
            @Override public void onResponse(Call<ApiResponse<List<MessageModel>>> c, Response<ApiResponse<List<MessageModel>>> r) {
                if (r.isSuccessful() && r.body() != null) messages.postValue(Resource.success(r.body().data));
                else messages.postValue(Resource.error("Ошибка"));
            }
            @Override public void onFailure(Call<ApiResponse<List<MessageModel>>> c, Throwable t) {
                messages.postValue(Resource.error(t.getMessage()));
            }
        });
    }
    public void sendMessage(String text) {
        RetrofitClient.api().sendMessage(chatId, new SendMessageRequest(text)).enqueue(new Callback<ApiResponse<MessageModel>>() {
            @Override public void onResponse(Call<ApiResponse<MessageModel>> c, Response<ApiResponse<MessageModel>> r) { loadMessages(); }
            @Override public void onFailure(Call<ApiResponse<MessageModel>> c, Throwable t) {}
        });
    }
    public LiveData<Resource<List<MessageModel>>> getMessages() { return messages; }
    public LiveData<NexaWebSocketClient.WsMessage> getNewMessage() { return newMessage; }
    public long getMyUserId() { return SessionManager.get(getApplication()).getUserId(); }
}