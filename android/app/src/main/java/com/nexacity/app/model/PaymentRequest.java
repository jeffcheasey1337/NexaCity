package com.nexacity.app.model;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class PaymentRequest {
    public String method;  // CARD | CASH | NEXACOINS | SBERPAY
    public String cardToken;
}
