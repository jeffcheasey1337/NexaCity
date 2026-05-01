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

public class MenuAdapter extends RecyclerView.Adapter<MenuAdapter.VH> {
    interface OnAdd { void add(MenuItemModel item); }
    private final List<MenuItemModel> items;
    private final OnAdd onAdd;
    MenuAdapter(List<MenuItemModel> items, OnAdd onAdd) { this.items = items; this.onAdd = onAdd; }
    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_menu_item, p, false));
    }
    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        MenuItemModel item = items.get(pos);
        h.tvName.setText(item.name);
        h.tvDesc.setText(item.description);
        h.tvPrice.setText(String.format("%.0f ₽", item.price));
        h.tvWeight.setText(item.weightGrams + " г");
        Glide.with(h.ivPhoto).load(item.imageUrl).centerCrop().into(h.ivPhoto);
        h.btnAdd.setOnClickListener(v -> onAdd.add(item));
    }
    @Override public int getItemCount() { return items.size(); }
    static class VH extends RecyclerView.ViewHolder {
        android.widget.TextView tvName, tvDesc, tvPrice, tvWeight;
        android.widget.ImageView ivPhoto; android.widget.Button btnAdd;
        VH(View v) { super(v);
            tvName = v.findViewById(R.id.tvMenuName); tvDesc = v.findViewById(R.id.tvMenuDesc);
            tvPrice = v.findViewById(R.id.tvMenuPrice); tvWeight = v.findViewById(R.id.tvMenuWeight);
            ivPhoto = v.findViewById(R.id.ivMenuPhoto); btnAdd = v.findViewById(R.id.btnMenuAdd); }
    }
}
