package com.nexacity.app.ui.orders;
import android.os.Bundle;
import android.view.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.*;
import com.google.android.material.chip.ChipGroup;
import com.nexacity.app.R;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.model.*;
import retrofit2.*;
import java.util.List;

public class TransactionAdapter extends ListAdapter<TransactionModel, TransactionAdapter.VH> {

    TransactionAdapter() {
        super(new DiffUtil.ItemCallback<TransactionModel>() {
            @Override public boolean areItemsTheSame(@NonNull TransactionModel a, @NonNull TransactionModel b) { return a.id == b.id; }
            @Override public boolean areContentsTheSame(@NonNull TransactionModel a, @NonNull TransactionModel b) { return a.amount == b.amount; }
        });
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext())
            .inflate(R.layout.item_transaction, p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        TransactionModel t = getItem(pos);
        h.tvDesc.setText(t.description);
        h.tvDate.setText(String.valueOf(String.valueOf(t.createdAt)));
        boolean isPositive = t.amount > 0;
        h.tvAmount.setText((isPositive ? "+" : "") + t.amount + " монет");
        h.tvAmount.setTextColor(h.itemView.getContext().getColor(
            isPositive ? R.color.nexaGreen : R.color.nexaRed));
    }

    static class VH extends RecyclerView.ViewHolder {
        android.widget.TextView tvDesc, tvDate, tvAmount;
        VH(View v) {
            super(v);
            tvDesc   = v.findViewById(R.id.tvTxDesc);
            tvDate   = v.findViewById(R.id.tvTxDate);
            tvAmount = v.findViewById(R.id.tvTxAmount);
        }
    }
}
