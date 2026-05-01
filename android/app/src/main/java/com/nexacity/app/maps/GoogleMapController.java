package com.nexacity.app.maps;
import android.view.View;
import com.google.android.gms.maps.*;
import com.google.android.gms.maps.model.*;
import java.util.List;
public class GoogleMapController implements MapController, OnMapReadyCallback {
    private GoogleMap gMap;
    private MapReadyCallback readyCallback;
    @Override public void init(View container, MapReadyCallback callback) {
        this.readyCallback = callback;
        // container is a View wrapper
    }
    @Override public void onMapReady(GoogleMap map) {
        this.gMap = map;
        if (readyCallback != null) readyCallback.onReady();
    }
    @Override public void showRoute(LatLng from, LatLng to, RouteCallback callback) {
        if (gMap == null) { callback.onError("Map not ready"); return; }
        addMarker(from, "От");
        addMarker(to, "До");
        double dist = distanceBetween(from, to);
        int dur = (int)(dist / 40 * 60);
        callback.onRoute(List.of(from, to), dist, dur);
    }
    @Override public void addMarker(LatLng pos, String title) {
        if (gMap != null) gMap.addMarker(new MarkerOptions().position(pos).title(title));
    }
    @Override public void clear() { if (gMap != null) gMap.clear(); }
    @Override public void moveCamera(LatLng pos, float zoom) {
        if (gMap != null) gMap.moveCamera(CameraUpdateFactory.newLatLngZoom(pos, zoom));
    }
    @Override public void showMyLocation(boolean show) {
        // requires permission check in calling code
    }
    private double distanceBetween(LatLng a, LatLng b) {
        float[] res = new float[1];
        android.location.Location.distanceBetween(a.latitude, a.longitude, b.latitude, b.longitude, res);
        return res[0] / 1000.0;
    }
}