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

public class HomeCategoryAdapter extends RecyclerView.Adapter<HomeCategoryAdapter.VH> {
    interface OnClick { void onClick(CategoryModel c); }
    private final List<CategoryModel> items; private final OnClick onClick;
    HomeCategoryAdapter(List<CategoryModel> i, OnClick c) { this.items = i; this.onClick = c; }
    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_home_category, p, false));
    }
    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        CategoryModel cat = items.get(pos);
        h.tvName.setText(cat.name);
        Glide.with(h.ivIcon).load(cat.iconUrl).into(h.ivIcon);
        h.itemView.setOnClickListener(v -> onClick.onClick(cat));
    }
    @Override public int getItemCount() { return items.size(); }
    static class VH extends RecyclerView.ViewHolder {
        android.widget.TextView tvName; android.widget.ImageView ivIcon;
        VH(View v) { super(v); tvName = v.findViewById(R.id.tvCatName); ivIcon = v.findViewById(R.id.ivCatIcon); }
    }
}

// ── HomeRestaurantAdapter / HomeEventAdapter / HomeCourseAdapter — компактные карточки
