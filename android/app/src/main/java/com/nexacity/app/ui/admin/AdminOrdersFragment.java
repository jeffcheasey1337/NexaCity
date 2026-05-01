package com.nexacity.app.ui.admin;
import android.os.Bundle;
import android.view.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.nexacity.app.R;
import com.nexacity.app.viewmodel.AdminViewModel;
public class AdminOrdersFragment extends Fragment {
    private AdminViewModel vm;
    private AdminOrderAdapter adapter;
    @Override public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        return i.inflate(R.layout.fragment_admin_orders, c, false);
    }
    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        vm = new ViewModelProvider(requireActivity()).get(AdminViewModel.class);
        adapter = new AdminOrderAdapter(order -> vm.updateOrderStatus(order.id, "CONFIRMED"));
        RecyclerView rv = v.findViewById(R.id.rvOrders);
        if (rv != null) {
            rv.setLayoutManager(new LinearLayoutManager(requireContext()));
            rv.setAdapter(adapter);
        }
        vm.loadOrders(null, 1);
        vm.getOrders().observe(getViewLifecycleOwner(), res -> {
            if (res.isSuccess() && res.data != null) adapter.submitList(res.data);
        });
    }
}