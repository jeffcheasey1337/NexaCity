package com.nexacity.app.model;
public class VerifyPurchaseRequest {
    public String purchaseToken, productId, packageName;
    public int productType; // 0=inapp, 1=subs
}