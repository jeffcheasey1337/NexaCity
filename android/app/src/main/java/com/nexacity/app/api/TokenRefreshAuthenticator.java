package com.nexacity.app.api;
import android.content.Context;
import com.nexacity.app.utils.SessionManager;
import okhttp3.*;
import java.io.IOException;
public class TokenRefreshAuthenticator implements Authenticator {
    private final Context ctx;
    public TokenRefreshAuthenticator(Context ctx) { this.ctx = ctx; }
    @Override public Request authenticate(Route route, Response response) throws IOException {
        // TODO: refresh token logic
        SessionManager.get(ctx).logout();
        return null;
    }
}