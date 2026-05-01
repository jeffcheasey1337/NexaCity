package com.nexacity.app.adapter;
import android.view.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.*;
import com.bumptech.glide.Glide;
import com.nexacity.app.R;
import com.nexacity.app.model.*;
import java.util.List;

public class ProductAdapter extends ListAdapter<ProductModel, ProductAdapter.VH> {

    public interface OnClick { void onClick(ProductModel p); }
    public interface OnCart  { void onCart(ProductModel p); }

    private final OnClick onClick;
    private final OnCart  onCart;

    public ProductAdapter(OnClick onClick, OnCart onCart) {
        super(new DiffUtil.ItemCallback<ProductModel>() {
            @Override public boolean areItemsTheSame(@NonNull ProductModel a, @NonNull ProductModel b) { return a.id == b.id; }
            @Override public boolean areContentsTheSame(@NonNull ProductModel a, @NonNull ProductModel b) { return a.price == b.price && a.title.equals(b.title); }
        });
        this.onClick = onClick;
        this.onCart  = onCart;
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_product, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        ProductModel p = getItem(pos);
        h.tvTitle.setText(p.title);
        h.tvPrice.setText(String.format("%.0f ₽", p.price));
        h.tvRating.setText(String.valueOf(p.rating));
        if (p.oldPrice > 0 && p.oldPrice > p.price) {
            h.tvOldPrice.setVisibility(View.VISIBLE);
            h.tvOldPrice.setText(String.format("%.0f ₽", p.oldPrice));
            h.tvDiscount.setVisibility(View.VISIBLE);
            int pct = (int)(100 - (p.price / p.oldPrice * 100));
            h.tvDiscount.setText("-" + pct + "%");
        } else {
            h.tvOldPrice.setVisibility(View.GONE);
            h.tvDiscount.setVisibility(View.GONE);
        }
        if (p.imageUrls != null && !p.imageUrls.isEmpty()) {
            Glide.with(h.ivImage).load(p.imageUrls.get(0))
                .placeholder(R.drawable.ic_product_placeholder)
                .into(h.ivImage);
        }
        h.itemView.setOnClickListener(v -> onClick.onClick(p));
        h.btnAddToCart.setOnClickListener(v -> onCart.onCart(p));
    }

    static class VH extends RecyclerView.ViewHolder {
        android.widget.ImageView ivImage;
        android.widget.TextView  tvTitle, tvPrice, tvOldPrice, tvRating, tvDiscount;
        android.widget.ImageButton btnAddToCart;

        VH(View v) {
            super(v);
            ivImage      = v.findViewById(R.id.ivProductImage);
            tvTitle      = v.findViewById(R.id.tvProductTitle);
            tvPrice      = v.findViewById(R.id.tvProductPrice);
            tvOldPrice   = v.findViewById(R.id.tvProductOldPrice);
            tvRating     = v.findViewById(R.id.tvProductRating);
            tvDiscount   = v.findViewById(R.id.tvProductDiscount);
            btnAddToCart = v.findViewById(R.id.btnAddToCart);
        }
    }
}

// ════════════════════════════════════════════════════════
// RestaurantAdapter
// ════════════════════════════════════════════════════════
