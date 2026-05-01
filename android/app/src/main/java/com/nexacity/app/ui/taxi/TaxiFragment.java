// ════════════════════════════════════════════════════════
// TaxiFragment.java
// ════════════════════════════════════════════════════════
package com.nexacity.app.ui.taxi;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.*;
import androidx.annotation.*;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.*;
import com.google.android.gms.location.*;
import com.google.android.gms.maps.*;
import com.google.android.gms.maps.model.*;
import com.nexacity.app.R;
import com.nexacity.app.databinding.FragmentTaxiBinding;
import com.nexacity.app.model.*;
import com.nexacity.app.viewmodel.TaxiViewModel;
import java.util.Arrays;
import java.util.List;

public class TaxiFragment extends Fragment implements OnMapReadyCallback {

    private FragmentTaxiBinding b;
    private TaxiViewModel vm;
    private GoogleMap gMap;
    private FusedLocationProviderClient fusedClient;
    private LatLng fromLatLng, toLatLng;
    private String selectedClass = "ECONOMY";

    @Override
    public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        b = FragmentTaxiBinding.inflate(i, c, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        vm = new ViewModelProvider(this).get(TaxiViewModel.class);
        fusedClient = LocationServices.getFusedLocationProviderClient(requireActivity());

        SupportMapFragment mapFrag = (SupportMapFragment)
            getChildFragmentManager().findFragmentById(R.id.mapFragment);
        if (mapFrag != null) mapFrag.getMapAsync(this);

        setupCarClasses();
        setupBookButton();
        observe();
        requestLocation();
    }

    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        gMap = map;
        gMap.getUiSettings().setMyLocationButtonEnabled(false);
        gMap.getUiSettings().setZoomControlsEnabled(false);
        gMap.setOnMapClickListener(latLng -> {
            toLatLng = latLng;
            b.tvTo.setText(latLng.latitude + ", " + latLng.longitude);
            gMap.clear();
            if (fromLatLng != null) addMarkers();
            if (fromLatLng != null) estimateRide();
        });
    }

    @SuppressLint("MissingPermission")
    private void requestLocation() {
        if (ContextCompat.checkSelfPermission(requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            fusedClient.getLastLocation().addOnSuccessListener(loc -> {
                if (loc != null) {
                    fromLatLng = new LatLng(loc.getLatitude(), loc.getLongitude());
                    b.tvFrom.setText("Моё местоположение");
                    gMap.moveCamera(CameraUpdateFactory.newLatLngZoom(fromLatLng, 15f));
                    vm.loadNearbyDrivers(loc.getLatitude(), loc.getLongitude());
                }
            });
        } else {
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 100);
        }
    }

    private void addMarkers() {
        if (fromLatLng != null)
            gMap.addMarker(new MarkerOptions().position(fromLatLng).title("Откуда"));
        if (toLatLng != null)
            gMap.addMarker(new MarkerOptions().position(toLatLng).title("Куда"));
        if (fromLatLng != null && toLatLng != null)
            gMap.animateCamera(CameraUpdateFactory.newLatLngBounds(
                new LatLngBounds(
                    new LatLng(Math.min(fromLatLng.latitude, toLatLng.latitude),
                               Math.min(fromLatLng.longitude, toLatLng.longitude)),
                    new LatLng(Math.max(fromLatLng.latitude, toLatLng.latitude),
                               Math.max(fromLatLng.longitude, toLatLng.longitude))
                ), 100));
    }

    private void estimateRide() {
        if (fromLatLng == null || toLatLng == null) return;
        vm.estimateRide(fromLatLng.latitude, fromLatLng.longitude,
                        toLatLng.latitude,   toLatLng.longitude);
    }

    private void setupCarClasses() {
        List<String[]> classes = Arrays.asList(
            new String[]{"ECONOMY",  "Эконом",  "249"},
            new String[]{"COMFORT",  "Комфорт", "399"},
            new String[]{"BUSINESS", "Бизнес",  "699"},
            new String[]{"MINIVAN",  "Минивэн", "599"}
        );
        CarClassAdapter adapter = new CarClassAdapter(classes, cls -> {
            selectedClass = cls;
            vm.setClass(cls);
        });
        b.rvCarClasses.setLayoutManager(
            new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        b.rvCarClasses.setAdapter(adapter);
    }

    private void setupBookButton() {
        b.btnBook.setOnClickListener(v -> {
            if (fromLatLng == null || toLatLng == null) {
                com.google.android.material.snackbar.Snackbar
                    .make(requireView(), "Укажи точку назначения на карте", 2000).show();
                return;
            }
            BookRideRequest req = new BookRideRequest();
            req.fromLat = fromLatLng.latitude; req.fromLng = fromLatLng.longitude;
            req.toLat   = toLatLng.latitude;   req.toLng   = toLatLng.longitude;
            req.fromAddress = b.tvFrom.getText().toString();
            req.toAddress   = b.tvTo.getText().toString();
            req.carClass    = selectedClass;
            vm.bookRide(req);
        });
    }

    private void observe() {
        vm.getEstimate().observe(getViewLifecycleOwner(), res -> {
            if (!res.isSuccess() || res.data == null) return;
            var e = res.data;
            if (e.classes != null && !e.classes.isEmpty()) {
                for (var cls : e.classes) {
                    if (cls.carClass.equals(selectedClass)) {
                        b.tvPrice.setText(String.format("%.0f ₽", cls.price));
                        b.tvEta.setText("Водитель через " + cls.waitMinutes + " мин");
                        break;
                    }
                }
            }
            b.tvDistance.setText(String.format("%.1f км", e.distanceKm));
        });

        vm.getNearbyDrivers().observe(getViewLifecycleOwner(), res -> {
            if (!res.isSuccess() || res.data == null || gMap == null) return;
            for (var driver : res.data) {
                gMap.addMarker(new MarkerOptions()
                    .position(new LatLng(driver.lat, driver.lng))
                    .title(driver.name));
            }
        });

        vm.getActiveRide().observe(getViewLifecycleOwner(), res -> {
            if (!res.isSuccess() || res.data == null) return;
            Bundle args = new Bundle();
            args.putLong("rideId", res.data.id);
            Navigation.findNavController(requireView())
                .navigate(R.id.action_taxi_to_ride, args);
        });
    }

    @Override public void onDestroyView() { super.onDestroyView(); b = null; }
}

// ════════════════════════════════════════════════════════
