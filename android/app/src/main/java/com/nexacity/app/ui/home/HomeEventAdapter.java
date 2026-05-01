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

public class HomeEventAdapter extends RecyclerView.Adapter<HomeEventAdapter.VH> {
    interface OnClick { void onClick(EventModel e); }
    private final List<EventModel> items; private final OnClick onClick;
    HomeEventAdapter(List<EventModel> i, OnClick c) { this.items = i; this.onClick = c; }
    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_home_event, p, false));
    }
    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        EventModel e = items.get(pos);
        h.tvTitle.setText(e.title); h.tvVenue.setText(e.venue);
        h.tvPrice.setText(String.format("от %.0f ₽", e.minPrice));
        Glide.with(h.ivPhoto).load(e.imageUrl).centerCrop().into(h.ivPhoto);
        h.itemView.setOnClickListener(v -> onClick.onClick(e));
    }
    @Override public int getItemCount() { return items.size(); }
    static class VH extends RecyclerView.ViewHolder {
        android.widget.TextView tvTitle, tvVenue, tvPrice; android.widget.ImageView ivPhoto;
        VH(View v) { super(v); tvTitle = v.findViewById(R.id.tvHomeEventTitle); tvVenue = v.findViewById(R.id.tvHomeEventVenue); tvPrice = v.findViewById(R.id.tvHomeEventPrice); ivPhoto = v.findViewById(R.id.ivHomeEventPhoto); }
    }
}
