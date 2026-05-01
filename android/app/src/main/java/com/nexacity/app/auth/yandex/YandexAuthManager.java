package com.nexacity.app.auth.yandex;
import android.app.Activity;
import android.content.Context;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.model.*;
import com.nexacity.app.utils.SessionManager;
import retrofit2.*;
public class YandexAuthManager {
    public interface Callback { void onSuccess(); void onError(String msg); }
    private final Context ctx;
    public YandexAuthManager(Context ctx) { this.ctx = ctx; }
    public void login(Activity activity, Callback cb) {
        // Yandex SDK not included — placeholder
        cb.onError("Yandex auth not configured");
    }
    private void sendTokenToServer(String token, Callback cb) {
        OAuthRequest req = new OAuthRequest();
        req.provider = "YANDEX"; req.accessToken = token;
        RetrofitClient.api().loginWithOAuth(req).enqueue(new retrofit2.Callback<ApiResponse<AuthResult>>() {
            @Override public void onResponse(Call<ApiResponse<AuthResult>> c, Response<ApiResponse<AuthResult>> r) {
                if (r.isSuccessful() && r.body() != null && r.body().success) {
                    AuthResult res = r.body().data;
                    SessionManager.get(ctx).saveSession(res.accessToken, res.refreshToken, res.user);
                    cb.onSuccess();
                } else cb.onError("Server error");
            }
            @Override public void onFailure(Call<ApiResponse<AuthResult>> c, Throwable t) { cb.onError(t.getMessage()); }
        });
    }
}