package com.nexacity.app.ui.food;
import android.os.Bundle;
import android.view.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.*;
import com.bumptech.glide.Glide;
import com.nexacity.app.R;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.databinding.FragmentFoodBinding;
import com.nexacity.app.model.*;
import retrofit2.*;
import java.util.*;

public class RestaurantListAdapter extends ListAdapter<RestaurantModel, RestaurantListAdapter.VH> {
    interface OnClick { void onClick(RestaurantModel r); }
    private final OnClick onClick;
    RestaurantListAdapter(OnClick onClick) {
        super(new DiffUtil.ItemCallback<RestaurantModel>() {
            @Override public boolean areItemsTheSame(@NonNull RestaurantModel a, @NonNull RestaurantModel b) { return a.id == b.id; }
            @Override public boolean areContentsTheSame(@NonNull RestaurantModel a, @NonNull RestaurantModel b) { return a.rating == b.rating; }
        });
        this.onClick = onClick;
    }
    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_restaurant, p, false));
    }
    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        RestaurantModel r = getItem(pos);
        h.tvName.setText(r.name);
        h.tvCuisine.setText(r.cuisineType);
        h.tvRating.setText("★ " + r.rating);
        h.tvTime.setText(r.deliveryTimeMin + "-" + r.deliveryTimeMax + " мин");
        h.tvMinOrder.setText("от " + (int)r.minOrderAmount + " ₽");
        Glide.with(h.ivCover).load(r.imageUrl).centerCrop()
            .placeholder(R.drawable.ic_food).into(h.ivCover);
        h.itemView.setOnClickListener(v -> onClick.onClick(r));
    }
    static class VH extends RecyclerView.ViewHolder {
        android.widget.TextView tvName, tvCuisine, tvRating, tvTime, tvMinOrder;
        android.widget.ImageView ivCover;
        VH(View v) { super(v);
            tvName = v.findViewById(R.id.tvRestName); tvCuisine = v.findViewById(R.id.tvRestCuisine);
            tvRating = v.findViewById(R.id.tvRestRating); tvTime = v.findViewById(R.id.tvRestTime);
            tvMinOrder = v.findViewById(R.id.tvRestMinOrder); ivCover = v.findViewById(R.id.ivRestCover); }
    }
}

// ════════════════════════════════════════════════════════
// MenuAdapter — блюда с кнопкой +
// ════════════════════════════════════════════════════════
