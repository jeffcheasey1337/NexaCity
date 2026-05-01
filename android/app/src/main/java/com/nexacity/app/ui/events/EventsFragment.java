// ════════════════════════════════════════════════════════
// EventsFragment.java
// ════════════════════════════════════════════════════════
package com.nexacity.app.ui.events;

import android.os.Bundle;
import android.view.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.nexacity.app.R;
import com.nexacity.app.adapter.EventAdapter;
import com.nexacity.app.databinding.FragmentEventsBinding;
import com.nexacity.app.viewmodel.EventsViewModel;

public class EventsFragment extends Fragment {

    private FragmentEventsBinding b;
    private EventsViewModel vm;
    private EventAdapter adapter;
    private String selectedType = null;

    @Override
    public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        b = FragmentEventsBinding.inflate(i, c, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        vm = new ViewModelProvider(this).get(EventsViewModel.class);

        setupRecycler();
        setupChips();
        setupSwipeRefresh();
        observe();

        vm.loadEvents(null);
    }

    private void setupRecycler() {
        adapter = new EventAdapter(event -> {
            Bundle args = new Bundle();
            args.putLong("eventId", event.id);
            Navigation.findNavController(requireView())
                .navigate(R.id.action_events_to_detail, args);
        });
        b.rvEvents.setLayoutManager(new LinearLayoutManager(requireContext()));
        b.rvEvents.setAdapter(adapter);
    }

    private void setupChips() {
        b.chipAll.setOnCheckedChangeListener((v, c) -> { if (c) { selectedType = null; vm.loadEvents(null); } });
        b.chipConcert.setOnCheckedChangeListener((v, c) -> { if (c) { selectedType = "CONCERT"; vm.loadEvents("CONCERT"); } });
        b.chipTheater.setOnCheckedChangeListener((v, c) -> { if (c) { selectedType = "THEATER"; vm.loadEvents("THEATER"); } });
        b.chipCinema.setOnCheckedChangeListener((v, c) -> { if (c) { selectedType = "CINEMA"; vm.loadEvents("CINEMA"); } });
        b.chipSport.setOnCheckedChangeListener((v, c) -> { if (c) { selectedType = "SPORT"; vm.loadEvents("SPORT"); } });
        b.chipExhibition.setOnCheckedChangeListener((v, c) -> { if (c) { selectedType = "EXHIBITION"; vm.loadEvents("EXHIBITION"); } });
    }

    private void setupSwipeRefresh() {
        b.swipeRefresh.setColorSchemeColors(requireContext().getColor(R.color.nexaBlue));
        b.swipeRefresh.setOnRefreshListener(() -> {
            vm.loadEvents(selectedType);
            b.swipeRefresh.setRefreshing(false);
        });
    }

    private void observe() {
        vm.getEvents().observe(getViewLifecycleOwner(), res -> {
            if (res.isSuccess() && res.data != null) {
                adapter.submitList(res.data);
            }
            if (res.isError()) {
                com.google.android.material.snackbar.Snackbar
                    .make(requireView(), res.message, 3000).show();
            }
        });
    }

    @Override public void onDestroyView() { super.onDestroyView(); b = null; }
}

// ════════════════════════════════════════════════════════
