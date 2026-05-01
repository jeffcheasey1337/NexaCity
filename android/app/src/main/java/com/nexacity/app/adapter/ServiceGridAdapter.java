package com.nexacity.app.adapter;
import android.view.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.*;
import com.bumptech.glide.Glide;
import com.nexacity.app.R;
import com.nexacity.app.model.*;
import java.util.List;

public class ServiceGridAdapter extends RecyclerView.Adapter<ServiceGridAdapter.VH> {

    public interface OnClick { void onClick(int actionId); }

    private final int[][] services;
    private final OnClick onClick;

    ServiceGridAdapter(int[][] services, OnClick onClick) {
        this.services = services;
        this.onClick  = onClick;
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_service, p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        int[] s = services[pos];
        h.ivIcon.setImageResource(s[0]);
        h.tvLabel.setText(s[1]);
        h.itemView.setOnClickListener(v -> onClick.onClick(s[2]));
    }

    @Override public int getItemCount() { return services.length; }

    static class VH extends RecyclerView.ViewHolder {
        android.widget.ImageView ivIcon;
        android.widget.TextView  tvLabel;
        VH(View v) {
            super(v);
            ivIcon  = v.findViewById(R.id.ivServiceIcon);
            tvLabel = v.findViewById(R.id.tvServiceLabel);
        }
    }
}

// ════════════════════════════════════════════════════════
// NotificationAdapter
// ════════════════════════════════════════════════════════
