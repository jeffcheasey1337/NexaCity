package com.nexacity.app.adapter;
import android.view.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.*;
import com.bumptech.glide.Glide;
import com.nexacity.app.R;
import com.nexacity.app.model.*;
import java.util.List;

public class RentalAdapter extends ListAdapter<RentalModel, RentalAdapter.VH> {

    public interface OnClick { void onClick(RentalModel r); }
    private final OnClick onClick;

    public RentalAdapter(OnClick onClick) {
        super(new DiffUtil.ItemCallback<RentalModel>() {
            @Override public boolean areItemsTheSame(@NonNull RentalModel a, @NonNull RentalModel b) { return a.id == b.id; }
            @Override public boolean areContentsTheSame(@NonNull RentalModel a, @NonNull RentalModel b) { return a.pricePerMonth == b.pricePerMonth; }
        });
        this.onClick = onClick;
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_rental, p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        RentalModel r = getItem(pos);
        h.tvTitle.setText(r.title);
        h.tvType.setText(r.type);
        h.tvCity.setText(r.city);
        h.tvArea.setText((int)r.areaSqm + " м² · " + r.rooms + " комн.");
        h.tvRating.setText(String.valueOf(r.rating));

        if ("SHORT".equals(r.rentalPeriod))
            h.tvPrice.setText((int)r.pricePerNight + " ₽/сут");
        else
            h.tvPrice.setText((int)r.pricePerMonth + " ₽/мес");

        if (r.imageUrls != null && !r.imageUrls.isEmpty()) {
            Glide.with(h.ivPhoto).load(r.imageUrls.get(0))
                .placeholder(R.drawable.ic_rental_placeholder).into(h.ivPhoto);
        }
        h.itemView.setOnClickListener(v -> onClick.onClick(r));
    }

    static class VH extends RecyclerView.ViewHolder {
        android.widget.ImageView ivPhoto;
        android.widget.TextView  tvTitle, tvType, tvCity, tvArea, tvRating, tvPrice;
        VH(View v) {
            super(v);
            ivPhoto  = v.findViewById(R.id.ivRentalPhoto);
            tvTitle  = v.findViewById(R.id.tvRentalTitle);
            tvType   = v.findViewById(R.id.tvRentalType);
            tvCity   = v.findViewById(R.id.tvRentalCity);
            tvArea   = v.findViewById(R.id.tvRentalArea);
            tvRating = v.findViewById(R.id.tvRentalRating);
            tvPrice  = v.findViewById(R.id.tvRentalPrice);
        }
    }
}

// ════════════════════════════════════════════════════════
// ServiceGridAdapter — home screen 8-icon grid
// ════════════════════════════════════════════════════════
