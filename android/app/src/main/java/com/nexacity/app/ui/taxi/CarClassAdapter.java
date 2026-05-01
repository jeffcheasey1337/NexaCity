package com.nexacity.app.ui.taxi;
import android.view.*;
import androidx.annotation.*;
import androidx.recyclerview.widget.*;
import com.nexacity.app.R;
import java.util.List;
public class CarClassAdapter extends RecyclerView.Adapter<CarClassAdapter.VH> {
    interface OnSelect { void select(String cls); }
    private final List<String[]> items;
    private final OnSelect onSelect;
    public CarClassAdapter(List<String[]> items, OnSelect onSelect) {
        this.items = items; this.onSelect = onSelect;
    }
    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext())
            .inflate(R.layout.item_car_class, p, false));
    }
    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        String[] it = items.get(pos);
        h.tvClass.setText(it[1]);
        h.tvPrice.setText("от " + it[2] + " ₽");
        h.itemView.setOnClickListener(v -> onSelect.select(it[0]));
    }
    @Override public int getItemCount() { return items.size(); }
    static class VH extends RecyclerView.ViewHolder {
        android.widget.TextView tvClass, tvPrice;
        VH(View v) { super(v);
            tvClass = v.findViewById(R.id.tvCarClass);
            tvPrice = v.findViewById(R.id.tvCarPrice);
        }
    }
}