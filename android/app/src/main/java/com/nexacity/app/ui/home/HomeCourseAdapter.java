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

public class HomeCourseAdapter extends RecyclerView.Adapter<HomeCourseAdapter.VH> {
    interface OnClick { void onClick(CourseModel c); }
    private final List<CourseModel> items; private final OnClick onClick;
    HomeCourseAdapter(List<CourseModel> i, OnClick c) { this.items = i; this.onClick = c; }
    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_home_course, p, false));
    }
    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        CourseModel c = items.get(pos);
        h.tvTitle.setText(c.title); h.tvRating.setText("★ " + c.rating);
        h.tvPrice.setText(c.isFree ? "Бесплатно" : String.format("%.0f ₽", c.price));
        Glide.with(h.ivPhoto).load(c.imageUrl).centerCrop().into(h.ivPhoto);
        h.itemView.setOnClickListener(v -> onClick.onClick(c));
    }
    @Override public int getItemCount() { return items.size(); }
    static class VH extends RecyclerView.ViewHolder {
        android.widget.TextView tvTitle, tvRating, tvPrice; android.widget.ImageView ivPhoto;
        VH(View v) { super(v); tvTitle = v.findViewById(R.id.tvHomeCourseTitle); tvRating = v.findViewById(R.id.tvHomeCourseRating); tvPrice = v.findViewById(R.id.tvHomeCoursePrice); ivPhoto = v.findViewById(R.id.ivHomeCoursePhoto); }
    }
}
