package com.nexacity.app.api;
import android.content.Context;
import com.nexacity.app.BuildConfig;
import com.nexacity.app.NexaCityApp;
import com.nexacity.app.utils.SessionManager;
import okhttp3.*;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import java.util.concurrent.TimeUnit;

public class RetrofitClient {
    private static volatile RetrofitClient INSTANCE;
    private final NexaCityApi nexaApi;

    private RetrofitClient(Context ctx) {
        SessionManager session = SessionManager.get(ctx);

        Interceptor authInterceptor = chain -> {
            Request original = chain.request();
            Request.Builder builder = original.newBuilder()
                .header("Accept", "application/json")
                .header("X-App-Version", BuildConfig.VERSION_NAME);
            String token = session.getAccessToken();
            if (token != null) builder.header("Authorization", "Bearer " + token);
            return chain.proceed(builder.build());
        };

        HttpLoggingInterceptor logger = new HttpLoggingInterceptor();
        logger.setLevel(BuildConfig.DEBUG
            ? HttpLoggingInterceptor.Level.BODY
            : HttpLoggingInterceptor.Level.NONE);

        OkHttpClient client = new OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(logger)
            .authenticator(new TokenRefreshAuthenticator(ctx))
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build();

        nexaApi = new Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(NexaCityApi.class);
    }

    public static RetrofitClient get(Context ctx) {
        if (INSTANCE == null) synchronized (RetrofitClient.class) {
            if (INSTANCE == null) INSTANCE = new RetrofitClient(ctx.getApplicationContext());
        }
        return INSTANCE;
    }

    // Static convenience accessor — единственный метод api()
    public static NexaCityApi api() {
        return get(NexaCityApp.get()).nexaApi;
    }
}