package com.nexacity.app.ui.taxi;
import android.os.Bundle;
import android.view.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import com.google.android.gms.maps.*;
import com.google.android.gms.maps.model.*;
import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.widget.*;
import com.nexacity.app.R;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.databinding.FragmentTaxiBinding;
import com.nexacity.app.model.*;
import retrofit2.*;
import java.util.Arrays;

public class TaxiClassAdapter extends androidx.recyclerview.widget.RecyclerView.Adapter<TaxiClassAdapter.VH> {
    interface OnSelect { void select(String cls); }
    private final String[] classes, labels;
    private final int[] icons;
    private final OnSelect onSelect;
    private int selected = 0;

    TaxiClassAdapter(String[] classes, String[] labels, int[] icons, OnSelect onSelect) {
        this.classes = classes; this.labels = labels; this.icons = icons; this.onSelect = onSelect;
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext())
            .inflate(R.layout.item_taxi_class, p, false));
    }

    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        h.tvLabel.setText(labels[pos]);
        h.ivIcon.setImageResource(icons[pos]);
        h.itemView.setSelected(pos == selected);
        h.itemView.setBackgroundResource(pos == selected
            ? R.drawable.bg_chip_blue : R.drawable.bg_chip_glass);
        h.itemView.setOnClickListener(v -> {
            int prev = selected; selected = pos;
            notifyItemChanged(prev); notifyItemChanged(pos);
            onSelect.select(classes[pos]);
        });
    }
    @Override public int getItemCount() { return classes.length; }
    static class VH extends androidx.recyclerview.widget.RecyclerView.ViewHolder {
        android.widget.TextView tvLabel; android.widget.ImageView ivIcon;
        VH(View v) { super(v); tvLabel = v.findViewById(R.id.tvClassLabel); ivIcon = v.findViewById(R.id.ivClassIcon); }
    }
}

// ════════════════════════════════════════════════════════
// RideTrackingFragment — отслеживание поездки
// ════════════════════════════════════════════════════════
