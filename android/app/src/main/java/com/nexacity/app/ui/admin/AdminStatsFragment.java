package com.nexacity.app.ui.admin;
import android.os.Bundle;
import android.view.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.nexacity.app.R;
import com.nexacity.app.viewmodel.AdminViewModel;
public class AdminStatsFragment extends Fragment {
    private AdminViewModel vm;
    @Override public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        return i.inflate(R.layout.fragment_admin_stats, c, false);
    }
    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        vm = new ViewModelProvider(requireActivity()).get(AdminViewModel.class);
        vm.loadDetailedStats();
        vm.getStats().observe(getViewLifecycleOwner(), res -> {
            if (res.isSuccess() && res.data != null) {
                android.widget.TextView tv = v.findViewById(R.id.tvStatsInfo);
                if (tv != null) tv.setText("Пользователи: " + res.data.totalUsers);
            }
        });
    }
}