// ════════════════════════════════════════════════════════
// NotificationsFragment.java
// ════════════════════════════════════════════════════════
package com.nexacity.app.ui;

import android.os.Bundle;
import android.view.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.nexacity.app.R;
import com.nexacity.app.adapter.NotificationAdapter;
import com.nexacity.app.databinding.FragmentNotificationsBinding;
import com.nexacity.app.viewmodel.NotificationsViewModel;

public class NotificationsFragment extends Fragment {

    private FragmentNotificationsBinding b;
    private NotificationsViewModel vm;

    @Override
    public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        b = FragmentNotificationsBinding.inflate(i, c, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        vm = new ViewModelProvider(this).get(NotificationsViewModel.class);

        NotificationAdapter adapter = new NotificationAdapter(notif -> {
            // Handle deep link navigation
            if (notif.deepLink != null && !notif.deepLink.isEmpty()) {
                android.net.Uri uri = android.net.Uri.parse(notif.deepLink);
                Navigation.findNavController(requireView()).navigate(uri);
            }
        });

        b.rvNotifications.setLayoutManager(new LinearLayoutManager(requireContext()));
        b.rvNotifications.setAdapter(adapter);

        b.btnMarkAllRead.setOnClickListener(v -> vm.markAllRead());

        vm.getNotifications().observe(getViewLifecycleOwner(), res -> {
            if (res.isSuccess() && res.data != null) {
                adapter.submitList(res.data);
            }
        });

        vm.load();
    }

    @Override public void onDestroyView() { super.onDestroyView(); b = null; }
}

// ════════════════════════════════════════════════════════
