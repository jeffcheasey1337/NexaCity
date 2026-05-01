package com.nexacity.app.ui.market.paging;
import android.view.*;
import androidx.annotation.*;
import androidx.paging.*;
import androidx.recyclerview.widget.*;
import com.nexacity.app.R;
import com.nexacity.app.model.ProductModel;
public class ProductPagingAdapter extends PagingDataAdapter<ProductModel, ProductPagingAdapter.VH> {
    interface OnClick { void click(ProductModel p); }
    private final OnClick onClick;
    public ProductPagingAdapter(OnClick onClick) {
        super(new DiffUtil.ItemCallback<ProductModel>() {
            @Override public boolean areItemsTheSame(@NonNull ProductModel a, @NonNull ProductModel b) { return a.id == b.id; }
            @Override public boolean areContentsTheSame(@NonNull ProductModel a, @NonNull ProductModel b) { return a.name.equals(b.name); }
        });
        this.onClick = onClick;
    }
    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_product, p, false));
    }
    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        ProductModel m = getItem(pos);
        if (m != null) { h.tvName.setText(m.name); h.itemView.setOnClickListener(v -> onClick.click(m)); }
    }
    static class VH extends RecyclerView.ViewHolder {
        android.widget.TextView tvName;
        VH(View v) { super(v); tvName = v.findViewById(R.id.tvProductName); }
    }
}