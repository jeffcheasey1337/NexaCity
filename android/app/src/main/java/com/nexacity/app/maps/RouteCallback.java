package com.nexacity.app.maps;
import com.google.android.gms.maps.model.LatLng;
import java.util.List;
public interface RouteCallback {
    void onRoute(List<LatLng> points, double distanceKm, int durationMin);
    void onError(String msg);
}