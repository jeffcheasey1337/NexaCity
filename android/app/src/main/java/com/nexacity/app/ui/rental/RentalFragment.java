package com.nexacity.app.ui.rental;
import android.os.Bundle;
import android.view.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.*;
import com.nexacity.app.R;
import com.nexacity.app.adapter.RentalAdapter;
import com.nexacity.app.viewmodel.RentalViewModel;
public class RentalFragment extends Fragment {
    private RentalViewModel vm;
    private RentalAdapter adapter;
    private String selectedType = null;
    @Override public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        return i.inflate(R.layout.fragment_rental, c, false);
    }
    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        vm = new ViewModelProvider(this).get(RentalViewModel.class);
        adapter = new RentalAdapter(rental -> {
            Bundle args = new Bundle();
            args.putLong("rentalId", rental.id);
            androidx.navigation.Navigation.findNavController(requireView())
                .navigate(R.id.action_rental_to_detail, args);
        });
        androidx.recyclerview.widget.RecyclerView rv = v.findViewById(R.id.rvRentals);
        if (rv != null) {
            rv.setLayoutManager(new LinearLayoutManager(requireContext()));
            rv.setAdapter(adapter);
        }
        vm.loadRentals(null, null, null, null, 1);
        vm.getRentals().observe(getViewLifecycleOwner(), res -> {
            if (res.isSuccess() && res.data != null) adapter.submitList(res.data.items);
        });
    }
}