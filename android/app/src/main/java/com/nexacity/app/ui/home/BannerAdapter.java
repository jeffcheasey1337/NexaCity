package com.nexacity.app.ui.home;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.*;
import androidx.viewpager2.widget.ViewPager2;
import com.bumptech.glide.Glide;
import com.nexacity.app.R;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.databinding.FragmentHomeBinding;
import com.nexacity.app.model.*;
import com.nexacity.app.utils.SessionManager;
import retrofit2.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class BannerAdapter extends RecyclerView.Adapter<BannerAdapter.VH> {
    interface OnClick { void onClick(BannerModel b); }
    private final List<BannerModel> items; private final OnClick onClick;
    BannerAdapter(List<BannerModel> items, OnClick onClick) { this.items = items; this.onClick = onClick; }
    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        android.widget.ImageView iv = new android.widget.ImageView(p.getContext());
        iv.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        iv.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
        return new VH(iv);
    }
    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        BannerModel b = items.get(pos);
        Glide.with(h.iv).load(b.imageUrl).centerCrop().into(h.iv);
        h.iv.setOnClickListener(v -> onClick.onClick(b));
    }
    @Override public int getItemCount() { return items.size(); }
    static class VH extends RecyclerView.ViewHolder { android.widget.ImageView iv; VH(android.widget.ImageView iv) { super(iv); this.iv = iv; } }
}

// ── HomeCategoryAdapter ───────────────────────────────
