package com.nexacity.app.maps;
import android.view.View;
import com.google.android.gms.maps.model.LatLng;
public interface MapController {
    void init(View container, MapReadyCallback callback);
    void showRoute(LatLng from, LatLng to, RouteCallback callback);
    void addMarker(LatLng pos, String title);
    void clear();
    void moveCamera(LatLng pos, float zoom);
    void showMyLocation(boolean show);
}