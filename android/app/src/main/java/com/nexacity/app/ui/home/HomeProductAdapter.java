package com.nexacity.app.ui.home;
import android.view.*;
import android.widget.*;
import androidx.annotation.*;
import androidx.recyclerview.widget.*;
import com.bumptech.glide.Glide;
import com.nexacity.app.R;
import com.nexacity.app.model.ProductModel;
import java.util.List;
public class HomeProductAdapter extends RecyclerView.Adapter<HomeProductAdapter.VH> {
    private final List<ProductModel> items;
    public HomeProductAdapter(List<ProductModel> items) { this.items = items; }
    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_home_product, p, false));
    }
    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        ProductModel m = items.get(pos);
        h.tvName.setText(m.title != null ? m.title : m.name);
        h.tvPrice.setText(String.format("%.0f ₽", m.price));
        if (m.imageUrl != null)
            Glide.with(h.ivPhoto).load(m.imageUrl).centerCrop().into(h.ivPhoto);
    }
    @Override public int getItemCount() { return items == null ? 0 : items.size(); }
    static class VH extends RecyclerView.ViewHolder {
        ImageView ivPhoto; TextView tvName, tvPrice;
        VH(View v) { super(v);
            ivPhoto = v.findViewById(R.id.ivHomeCoursePhoto);
            tvName = v.findViewById(R.id.tvHomeCourseTitle);
            tvPrice = v.findViewById(R.id.tvHomeCoursePrice);
        }
    }
}