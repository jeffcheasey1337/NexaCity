package com.nexacity.app.ui.market.paging;
import android.view.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.paging.*;
import androidx.recyclerview.widget.DiffUtil;
import com.bumptech.glide.Glide;
import com.nexacity.app.R;
import com.nexacity.app.model.ProductModel;

public class ProductLoadStateAdapter
        extends LoadStateAdapter<ProductLoadStateAdapter.VH> {

    public interface OnRetry { void retry(); }
    private final OnRetry onRetry;

    ProductLoadStateAdapter(OnRetry onRetry) { this.onRetry = onRetry; }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, @NonNull LoadState loadState) {
        View v = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_load_state_footer, parent, false);
        return new VH(v, onRetry);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, @NonNull LoadState loadState) {
        holder.bind(loadState);
    }

    static class VH extends androidx.recyclerview.widget.RecyclerView.ViewHolder {
        android.widget.ProgressBar progressBar;
        android.widget.Button      btnRetry;
        android.widget.TextView    tvError;

        VH(View v, OnRetry onRetry) {
            super(v);
            progressBar = v.findViewById(R.id.progressBar);
            btnRetry    = v.findViewById(R.id.btnRetry);
            tvError     = v.findViewById(R.id.tvError);
            btnRetry.setOnClickListener(btn -> onRetry.retry());
        }

        void bind(LoadState state) {
            progressBar.setVisibility(
                state instanceof LoadState.Loading ? View.VISIBLE : View.GONE);
            btnRetry.setVisibility(
                state instanceof LoadState.Error ? View.VISIBLE : View.GONE);
            tvError.setVisibility(
                state instanceof LoadState.Error ? View.VISIBLE : View.GONE);
            if (state instanceof LoadState.Error error) {
                tvError.setText(error.getError().getMessage());
            }
        }
    }
}

// ════════════════════════════════════════════════════════
// MarketPagingViewModel — Paging 3 + фильтры
// ════════════════════════════════════════════════════════
