package com.nexacity.app.utils;
import android.content.Context;
import android.content.SharedPreferences;
import com.nexacity.app.model.UserModel;
public class SessionManager {
    private static volatile SessionManager INSTANCE;
    private final SharedPreferences prefs;
    private SessionManager(Context ctx) {
        prefs = ctx.getApplicationContext().getSharedPreferences("nexacity_prefs", Context.MODE_PRIVATE);
    }
    public static SessionManager get(Context ctx) {
        if (INSTANCE == null) synchronized (SessionManager.class) {
            if (INSTANCE == null) INSTANCE = new SessionManager(ctx);
        }
        return INSTANCE;
    }
    public void saveTokens(String access, String refresh) {
        prefs.edit().putString("access_token", access).putString("refresh_token", refresh).apply();
    }
    public void saveSession(String access, String refresh, long userId, String name) {
        prefs.edit().putString("access_token", access).putString("refresh_token", refresh)
            .putLong("user_id", userId).putString("user_name", name).apply();
    }
    public void saveSession(String access, String refresh, UserModel user) {
        if (user != null) saveSession(access, refresh, user.id, user.name);
        else saveTokens(access, refresh);
    }
    public void restoreFromToken(String access, String refresh) { saveTokens(access, refresh); }
    public void restoreFromToken(String token) { saveTokens(token, null); }
    public String getAccessToken() { return prefs.getString("access_token", null); }
    public String getRefreshToken() { return prefs.getString("refresh_token", null); }
    public long getUserId() { return prefs.getLong("user_id", 0); }
    public String getUserName() { return prefs.getString("user_name", null); }
    public String getRole() { return prefs.getString("user_role", "USER"); }
    public void saveRole(String role) { prefs.edit().putString("user_role", role).apply(); }
    public boolean isLoggedIn() { return getAccessToken() != null; }
    public void clear() { prefs.edit().clear().apply(); }
    public void logout() { clear(); }
}