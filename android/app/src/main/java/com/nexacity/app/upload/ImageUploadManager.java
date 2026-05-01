package com.nexacity.app.upload;
import android.content.Context;
import android.net.Uri;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.model.ApiResponse;
import com.nexacity.app.model.UploadResult;
import retrofit2.*;
import java.util.function.Consumer;
public class ImageUploadManager {
    private final Context ctx;
    public interface UploadCallback { void onSuccess(String url); void onError(String msg); }
    public ImageUploadManager(Context ctx) { this.ctx = ctx; }
    public void uploadImage(Uri uri, UploadCallback cb) {
        cb.onError("Upload not implemented");
    }
}