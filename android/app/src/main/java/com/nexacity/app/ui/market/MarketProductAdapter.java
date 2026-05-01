package com.nexacity.app.ui.market;
import android.view.*;
import android.widget.*;
import androidx.annotation.*;
import androidx.recyclerview.widget.*;
import com.bumptech.glide.Glide;
import com.nexacity.app.R;
import com.nexacity.app.model.ProductModel;
import java.util.*;
public class MarketProductAdapter extends RecyclerView.Adapter<MarketProductAdapter.VH> {
    public interface OnAddToCart { void onAdd(ProductModel item); }
    private List<ProductModel> items = new ArrayList<>();
    private final OnAddToCart listener;
    public MarketProductAdapter(OnAddToCart listener) { this.listener = listener; }
    public void setItems(List<ProductModel> list) { items = list; notifyDataSetChanged(); }
    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_market_product, p, false));
    }
    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        ProductModel m = items.get(pos);
        h.tvName.setText(m.title != null ? m.title : m.name);
        h.tvPrice.setText(String.format("%.0f ₽", m.price));
        if (m.oldPrice > 0 && m.oldPrice > m.price)
            h.tvOldPrice.setText(String.format("%.0f ₽", m.oldPrice));
        if (m.imageUrl != null) Glide.with(h.ivPhoto).load(m.imageUrl).centerCrop().into(h.ivPhoto);
        h.btnAdd.setOnClickListener(v -> listener.onAdd(m));
    }
    @Override public int getItemCount() { return items.size(); }
    static class VH extends RecyclerView.ViewHolder {
        ImageView ivPhoto; TextView tvName, tvPrice, tvOldPrice; Button btnAdd;
        VH(View v) { super(v);
            ivPhoto = v.findViewById(R.id.ivProductPhoto);
            tvName = v.findViewById(R.id.tvProductTitle);
            tvPrice = v.findViewById(R.id.tvProductPrice);
            tvOldPrice = v.findViewById(R.id.tvProductOldPrice);
            btnAdd = v.findViewById(R.id.btnAddToCart);
        }
    }
}