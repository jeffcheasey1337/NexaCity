package com.nexacity.app;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.*;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;
import com.nexacity.app.databinding.ActivityMainBinding;
public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding b;
    private NavController nav;
    private static final int[] HIDE_NAV = {
        R.id.chatFragment, R.id.lessonFragment,
        R.id.rideTrackingFragment, R.id.orderSuccessFragment
    };
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        setupNav();
    }
    private void setupNav() {
        NavHostFragment host = (NavHostFragment)
            getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment);
        if (host == null) return;
        nav = host.getNavController();
        // Настроить нижнюю навигацию вручную
        b.btnHome.setOnClickListener(v -> nav.navigate(R.id.homeFragment));
        b.btnMarket.setOnClickListener(v -> nav.navigate(R.id.marketFragment));
        b.btnFood.setOnClickListener(v -> nav.navigate(R.id.foodFragment));
        b.btnProfile.setOnClickListener(v -> nav.navigate(R.id.profileFragment));
        nav.addOnDestinationChangedListener((ctrl, dest, args) -> {
            boolean hide = false;
            for (int id : HIDE_NAV) if (dest.getId() == id) { hide = true; break; }
            b.bottomBar.setVisibility(hide ? View.GONE : View.VISIBLE);
        });
    }
    @Override
    public boolean onSupportNavigateUp() {
        return nav != null && (nav.navigateUp() || super.onSupportNavigateUp());
    }
}