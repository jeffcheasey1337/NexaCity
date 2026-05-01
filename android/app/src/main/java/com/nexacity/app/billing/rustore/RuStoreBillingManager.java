package com.nexacity.app.billing.rustore;
import android.content.Context;
public class RuStoreBillingManager {
    // RuStore Billing SDK not included — placeholder
    private final Context ctx;
    public RuStoreBillingManager(Context ctx) { this.ctx = ctx; }
    public void purchase(String productId, Runnable onSuccess, java.util.function.Consumer<String> onError) {
        onError.accept("RuStore billing not configured");
    }
}