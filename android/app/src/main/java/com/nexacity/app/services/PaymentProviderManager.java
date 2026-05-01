package com.nexacity.app.services;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.model.*;
import retrofit2.*;
public class PaymentProviderManager {
    private static final String TAG = "PaymentMgr";
    public interface PaymentCallback {
        void onSuccess(String paymentId);
        void onError(String msg);
    }
    private final Context ctx;
    public PaymentProviderManager(Context ctx) { this.ctx = ctx; }
    public void payWithYooKassa(Activity activity, long orderId, PaymentCallback callback) {
        RetrofitClient.api().createYooKassaPayment(orderId)
            .enqueue(new Callback<ApiResponse<PaymentTokenModel>>() {
                @Override public void onResponse(Call<ApiResponse<PaymentTokenModel>> c, Response<ApiResponse<PaymentTokenModel>> r) {
                    if (r.isSuccessful() && r.body() != null && r.body().success) {
                        String url = r.body().data.confirmationUrl;
                        Intent i = new Intent(ctx, WebPaymentActivity.class);
                        i.putExtra(WebPaymentActivity.EXTRA_URL, url);
                        activity.startActivity(i);
                    } else callback.onError("Не удалось создать платёж");
                }
                @Override public void onFailure(Call<ApiResponse<PaymentTokenModel>> c, Throwable t) {
                    callback.onError(t.getMessage());
                }
            });
    }
    public void payWithSber(Activity activity, long orderId, PaymentCallback callback) {
        RetrofitClient.api().createSberPayment(orderId)
            .enqueue(new Callback<ApiResponse<PaymentTokenModel>>() {
                @Override public void onResponse(Call<ApiResponse<PaymentTokenModel>> c, Response<ApiResponse<PaymentTokenModel>> r) {
                    if (r.isSuccessful() && r.body() != null && r.body().success) {
                        String url = r.body().data.confirmationUrl;
                        Intent i = new Intent(ctx, WebPaymentActivity.class);
                        i.putExtra(WebPaymentActivity.EXTRA_URL, url);
                        activity.startActivity(i);
                    } else callback.onError("Ошибка SberPay");
                }
                @Override public void onFailure(Call<ApiResponse<PaymentTokenModel>> c, Throwable t) {
                    callback.onError(t.getMessage());
                }
            });
    }
    public void verifyPayment(long orderId, String paymentId, PaymentCallback callback) {
        RetrofitClient.api().verifyOrderPayment(orderId, paymentId)
            .enqueue(new Callback<ApiResponse<PaymentResult>>() {
                @Override public void onResponse(Call<ApiResponse<PaymentResult>> c, Response<ApiResponse<PaymentResult>> r) {
                    if (r.isSuccessful() && r.body() != null && r.body().data.paid) {
                        callback.onSuccess(paymentId);
                    } else callback.onError("Оплата не подтверждена");
                }
                @Override public void onFailure(Call<ApiResponse<PaymentResult>> c, Throwable t) {
                    callback.onError(t.getMessage());
                }
            });
    }
}