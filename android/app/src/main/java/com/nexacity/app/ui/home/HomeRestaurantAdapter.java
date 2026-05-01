package com.nexacity.app.ui.home;
import android.view.*;
import android.widget.*;
import androidx.annotation.*;
import androidx.recyclerview.widget.*;
import com.bumptech.glide.Glide;
import com.nexacity.app.R;
import com.nexacity.app.model.RestaurantModel;
import java.util.List;
public class HomeRestaurantAdapter extends RecyclerView.Adapter<HomeRestaurantAdapter.VH> {
    private final List<RestaurantModel> items;
    public HomeRestaurantAdapter(List<RestaurantModel> items) { this.items = items; }
    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_home_restaurant, p, false));
    }
    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        RestaurantModel m = items.get(pos);
        h.tvName.setText(m.name);
        h.tvTime.setText(m.deliveryTimeMin + "-" + m.deliveryTimeMax + " min");
        h.tvRating.setText("★ " + m.rating);
        if (m.imageUrl != null)
            Glide.with(h.ivPhoto).load(m.imageUrl).centerCrop().into(h.ivPhoto);
    }
    @Override public int getItemCount() { return items == null ? 0 : items.size(); }
    static class VH extends RecyclerView.ViewHolder {
        ImageView ivPhoto; TextView tvName, tvTime, tvRating;
        VH(View v) { super(v);
            ivPhoto = v.findViewById(R.id.ivHomeRestPhoto);
            tvName = v.findViewById(R.id.tvHomeRestName);
            tvTime = v.findViewById(R.id.tvHomeRestTime);
            tvRating = v.findViewById(R.id.tvHomeRestRating);
        }
    }
}