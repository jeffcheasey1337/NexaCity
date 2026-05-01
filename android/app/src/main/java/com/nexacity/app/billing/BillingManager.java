package com.nexacity.app.billing;
import android.app.Activity;
import android.content.Context;
import android.util.Log;
import com.android.billingclient.api.*;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.model.*;
import java.util.List;
import retrofit2.*;
@SuppressWarnings("deprecation")
public class BillingManager implements PurchasesUpdatedListener {
    private static final String TAG = "BillingManager";
    public interface BillingCallback {
        void onPurchaseSuccess(String productId);
        void onPurchaseError(String msg);
    }
    private final Context ctx;
    private BillingClient billingClient;
    private BillingCallback callback;
    public BillingManager(Context ctx) {
        this.ctx = ctx;
        billingClient = BillingClient.newBuilder(ctx)
            .setListener(this)
            .enablePendingPurchases()
            .build();
    }
    public void connect(Runnable onReady) {
        billingClient.startConnection(new BillingClientStateListener() {
            @Override public void onBillingSetupFinished(BillingResult r) {
                if (r.getResponseCode() == BillingClient.BillingResponseCode.OK) onReady.run();
            }
            @Override public void onBillingServiceDisconnected() { Log.w(TAG, "disconnected"); }
        });
    }
    public void launchPurchase(Activity activity, String productId, BillingCallback cb) {
        this.callback = cb;
        List<QueryProductDetailsParams.Product> products = List.of(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(productId).setProductType(BillingClient.ProductType.INAPP).build());
        billingClient.queryProductDetailsAsync(
            QueryProductDetailsParams.newBuilder().setProductList(products).build(),
            (result, list) -> {
                if (list == null || list.isEmpty()) { cb.onPurchaseError("Not found"); return; }
                billingClient.launchBillingFlow(activity, BillingFlowParams.newBuilder()
                    .setProductDetailsParamsList(List.of(
                        BillingFlowParams.ProductDetailsParams.newBuilder()
                            .setProductDetails(list.get(0)).build())).build());
            });
    }
    @Override public void onPurchasesUpdated(BillingResult r, List<Purchase> purchases) {
        if (r.getResponseCode() != BillingClient.BillingResponseCode.OK || purchases == null) {
            if (callback != null) callback.onPurchaseError("Cancelled"); return;
        }
        for (Purchase p : purchases) verifyWithServer(p);
    }
    private void verifyWithServer(Purchase purchase) {
        VerifyPurchaseRequest req = new VerifyPurchaseRequest();
        req.purchaseToken = purchase.getPurchaseToken();
        req.productId = purchase.getProducts().isEmpty() ? "" : purchase.getProducts().get(0);
        req.packageName = ctx.getPackageName();
        RetrofitClient.api().verifyPurchase(req).enqueue(new Callback<ApiResponse<Void>>() {
            @Override public void onResponse(Call<ApiResponse<Void>> c, Response<ApiResponse<Void>> r) {
                if (r.isSuccessful() && callback != null) callback.onPurchaseSuccess(req.productId);
                else if (callback != null) callback.onPurchaseError("Failed");
            }
            @Override public void onFailure(Call<ApiResponse<Void>> c, Throwable t) {
                if (callback != null) callback.onPurchaseError(t.getMessage());
            }
        });
    }
    public void destroy() { if (billingClient != null) billingClient.endConnection(); }
}