package com.nexacity.app.adapter;
import android.view.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.*;
import com.bumptech.glide.Glide;
import com.nexacity.app.R;
import com.nexacity.app.model.*;
import java.util.List;

public class RestaurantAdapter extends ListAdapter<RestaurantModel, RestaurantAdapter.VH> {

    public interface OnClick { void onClick(RestaurantModel r); }
    private final OnClick onClick;

    public RestaurantAdapter(OnClick onClick) {
        super(new DiffUtil.ItemCallback<RestaurantModel>() {
            @Override public boolean areItemsTheSame(@NonNull RestaurantModel a, @NonNull RestaurantModel b) { return a.id == b.id; }
            @Override public boolean areContentsTheSame(@NonNull RestaurantModel a, @NonNull RestaurantModel b) { return a.rating == b.rating; }
        });
        this.onClick = onClick;
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_restaurant, p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        RestaurantModel r = getItem(pos);
        h.tvName.setText(r.name);
        h.tvCuisine.setText(r.cuisineType);
        h.tvRating.setText(String.valueOf(r.rating));
        h.tvDelivery.setText(r.deliveryTimeMin + "–" + r.deliveryTimeMax + " мин");
        h.tvMinOrder.setText("от " + (int)r.minOrderAmount + " ₽");
        h.tvStatus.setText(r.isOpen ? "Открыто" : "Закрыто");
        h.tvStatus.setTextColor(h.itemView.getContext().getColor(r.isOpen ? R.color.nexaGreen : R.color.nexaRed));
        Glide.with(h.ivLogo).load(r.logoUrl).placeholder(R.drawable.ic_restaurant_placeholder).into(h.ivLogo);
        h.itemView.setOnClickListener(v -> onClick.onClick(r));
    }

    static class VH extends RecyclerView.ViewHolder {
        android.widget.ImageView ivLogo;
        android.widget.TextView  tvName, tvCuisine, tvRating, tvDelivery, tvMinOrder, tvStatus;
        VH(View v) {
            super(v);
            ivLogo    = v.findViewById(R.id.ivRestaurantLogo);
            tvName    = v.findViewById(R.id.tvRestaurantName);
            tvCuisine = v.findViewById(R.id.tvCuisine);
            tvRating  = v.findViewById(R.id.tvRating);
            tvDelivery = v.findViewById(R.id.tvDeliveryTime);
            tvMinOrder = v.findViewById(R.id.tvMinOrder);
            tvStatus   = v.findViewById(R.id.tvStatus);
        }
    }
}

// ════════════════════════════════════════════════════════
// EventAdapter
// ════════════════════════════════════════════════════════
