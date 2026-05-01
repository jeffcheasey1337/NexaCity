package com.nexacity.app.model;
public class PaymentCardModel {
    public long id;
    public String last4, lastFour, brand, type, holderName, token, expiry;
    public int expMonth, expYear;
    public boolean isDefault;
}