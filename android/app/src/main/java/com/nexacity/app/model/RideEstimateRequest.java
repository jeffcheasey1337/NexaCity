package com.nexacity.app.model;
public class RideEstimateRequest {
    public double fromLat, fromLng, toLat, toLng;
    public String fromAddress, toAddress, carClass;
    public RideEstimateRequest() {}
    public RideEstimateRequest(double fromLat, double fromLng, double toLat, double toLng) {
        this.fromLat = fromLat; this.fromLng = fromLng;
        this.toLat = toLat; this.toLng = toLng;
    }
}