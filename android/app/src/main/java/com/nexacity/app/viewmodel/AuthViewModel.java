package com.nexacity.app.viewmodel;
import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.*;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.model.*;
import com.nexacity.app.utils.Resource;
import com.nexacity.app.utils.SessionManager;
import retrofit2.*;
public class AuthViewModel extends AndroidViewModel {
    private final MutableLiveData<Resource<AuthResult>> authState = new MutableLiveData<>();
    public AuthViewModel(@NonNull Application app) { super(app); }
    public void login(String email, String password) {
        authState.setValue(Resource.loading());
        RetrofitClient.api().login(new LoginRequest(email, password))
            .enqueue(new Callback<ApiResponse<AuthResult>>() {
                @Override public void onResponse(Call<ApiResponse<AuthResult>> c, Response<ApiResponse<AuthResult>> r) {
                    if (r.isSuccessful() && r.body() != null && r.body().success) {
                        SessionManager.get(getApplication()).saveTokens(
                            r.body().data.accessToken, r.body().data.refreshToken);
                        authState.postValue(Resource.success(r.body().data));
                    } else {
                        authState.postValue(Resource.error(r.body() != null ? r.body().message : "Ошибка"));
                    }
                }
                @Override public void onFailure(Call<ApiResponse<AuthResult>> c, Throwable t) {
                    authState.postValue(Resource.error(t.getMessage()));
                }
            });
    }
    public void loginWithGoogle(String idToken) {
        authState.setValue(Resource.loading());
        RetrofitClient.api().loginWithFirebase(new FirebaseAuthRequest(idToken, "GOOGLE"))
            .enqueue(new Callback<ApiResponse<AuthResult>>() {
                @Override public void onResponse(Call<ApiResponse<AuthResult>> c, Response<ApiResponse<AuthResult>> r) {
                    if (r.isSuccessful() && r.body() != null && r.body().success) {
                        SessionManager.get(getApplication()).saveTokens(
                            r.body().data.accessToken, r.body().data.refreshToken);
                        authState.postValue(Resource.success(r.body().data));
                    } else authState.postValue(Resource.error("Google auth failed"));
                }
                @Override public void onFailure(Call<ApiResponse<AuthResult>> c, Throwable t) {
                    authState.postValue(Resource.error(t.getMessage()));
                }
            });
    }
    public LiveData<Resource<AuthResult>> getAuthState() { return authState; }
}