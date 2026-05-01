package com.nexacity.app.ui.food;
import android.view.*;
import android.widget.*;
import androidx.annotation.*;
import androidx.recyclerview.widget.*;
import com.bumptech.glide.Glide;
import com.nexacity.app.R;
import com.nexacity.app.model.RestaurantModel;
import java.util.*;
public class FoodRestaurantAdapter extends RecyclerView.Adapter<FoodRestaurantAdapter.VH> {
    public interface OnClick { void onClick(RestaurantModel r); }
    private List<RestaurantModel> items = new ArrayList<>();
    private final OnClick listener;
    public FoodRestaurantAdapter(OnClick l) { this.listener = l; }
    public void setItems(List<RestaurantModel> list) { items = list; notifyDataSetChanged(); }
    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_food_restaurant, p, false));
    }
    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        RestaurantModel m = items.get(pos);
        h.tvName.setText(m.name);
        h.tvCuisine.setText(m.cuisineType);
        h.tvRating.setText("★ " + m.rating);
        h.tvTime.setText(m.deliveryTimeMin + "-" + m.deliveryTimeMax + " min");
        h.tvMinOrder.setText("Min: " + (int)m.minOrder + " ₽");
        if (m.imageUrl != null) Glide.with(h.ivCover).load(m.imageUrl).centerCrop().into(h.ivCover);
        h.itemView.setOnClickListener(v -> listener.onClick(m));
    }
    @Override public int getItemCount() { return items.size(); }
    static class VH extends RecyclerView.ViewHolder {
        ImageView ivCover; TextView tvName, tvCuisine, tvRating, tvTime, tvMinOrder;
        VH(View v) { super(v);
            ivCover = v.findViewById(R.id.ivRestCover);
            tvName = v.findViewById(R.id.tvRestName);
            tvCuisine = v.findViewById(R.id.tvRestCuisine);
            tvRating = v.findViewById(R.id.tvRestRating);
            tvTime = v.findViewById(R.id.tvRestTime);
            tvMinOrder = v.findViewById(R.id.tvRestMinOrder);
        }
    }
}