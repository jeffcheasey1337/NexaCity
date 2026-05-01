package com.nexacity.app.ui.search;
import android.os.Bundle;
import android.text.*;
import android.view.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.*;
import com.google.android.material.chip.Chip;
import com.google.android.material.tabs.TabLayoutMediator;
import com.nexacity.app.R;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.databinding.FragmentSearchBinding;
import com.nexacity.app.db.NexaCityDatabase;
import com.nexacity.app.db.entity.SearchHistoryEntity;
import com.nexacity.app.model.*;
import android.os.Handler;
import android.os.Looper;
import retrofit2.*;
import java.util.List;

public class SearchHistoryAdapter extends RecyclerView.Adapter<SearchHistoryAdapter.VH> {

    interface OnClick  { void onClick(String query); }
    interface OnDelete { void delete(String query); }

    private final List<SearchHistoryEntity> items;
    private final OnClick  onClick;
    private final OnDelete onDelete;

    SearchHistoryAdapter(List<SearchHistoryEntity> items,
                          OnClick onClick, OnDelete onDelete) {
        this.items = items; this.onClick = onClick; this.onDelete = onDelete;
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext())
            .inflate(R.layout.item_search_history, p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        String query = items.get(pos).query;
        h.tvQuery.setText(query);
        h.itemView.setOnClickListener(v -> onClick.onClick(query));
        h.btnDelete.setOnClickListener(v -> onDelete.delete(query));
    }

    @Override public int getItemCount() { return items != null ? items.size() : 0; }

    static class VH extends RecyclerView.ViewHolder {
        android.widget.TextView  tvQuery;
        android.widget.ImageButton btnDelete;
        VH(View v) {
            super(v);
            tvQuery   = v.findViewById(R.id.tvHistoryQuery);
            btnDelete = v.findViewById(R.id.btnDeleteHistory);
        }
    }
}

// ════════════════════════════════════════════════════════
// SearchHistoryEntity + SearchHistoryDao — Room
// ════════════════════════════════════════════════════════
