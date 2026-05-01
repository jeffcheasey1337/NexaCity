package com.nexacity.app.ui.events;
import android.os.Bundle;
import android.os.*;
import android.view.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.viewpager2.widget.ViewPager2;
import com.bumptech.glide.Glide;
import com.google.android.gms.maps.*;
import com.google.android.gms.maps.model.*;
import com.nexacity.app.R;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.databinding.FragmentEventDetailBinding;
import com.nexacity.app.model.*;
import com.nexacity.app.share.ShareManager;
import retrofit2.*;
import java.text.*;
import java.util.*;

public class ProgramAdapter extends androidx.recyclerview.widget.RecyclerView.Adapter<ProgramAdapter.VH> {
    private final List<ProgramItem> items;
    ProgramAdapter(List<ProgramItem> items) { this.items = items; }
    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_program, p, false));
    }
    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        ProgramItem item = items.get(pos);
        h.tvTime.setText(item.time);
        h.tvTitle.setText(item.title);
        h.tvDesc.setText(item.description);
    }
    @Override public int getItemCount() { return items.size(); }
    static class VH extends androidx.recyclerview.widget.RecyclerView.ViewHolder {
        android.widget.TextView tvTime, tvTitle, tvDesc;
        VH(View v) { super(v); tvTime = v.findViewById(R.id.tvProgramTime); tvTitle = v.findViewById(R.id.tvProgramTitle); tvDesc = v.findViewById(R.id.tvProgramDesc); }
    }
}

// ── EventPhotoAdapter ─────────────────────────────────
