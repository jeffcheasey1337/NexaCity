package com.nexacity.app.ui.social;
import android.animation.*;
import android.os.Bundle;
import android.view.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.paging.*;
import androidx.recyclerview.widget.*;
import com.bumptech.glide.Glide;
import com.nexacity.app.R;
import com.nexacity.app.databinding.FragmentSocialBinding;
import com.nexacity.app.model.*;
import com.nexacity.app.viewmodel.SocialViewModel;

public class PostLoadStateAdapter extends LoadStateAdapter<PostLoadStateAdapter.VH> {
    interface OnRetry { void retry(); }
    private final OnRetry onRetry;
    PostLoadStateAdapter(OnRetry r) { onRetry = r; }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, @NonNull LoadState s) {
        return new VH(LayoutInflater.from(p.getContext())
            .inflate(R.layout.item_load_state_footer, p, false), onRetry);
    }
    @Override public void onBindViewHolder(@NonNull VH h, @NonNull LoadState s) {
        h.pb.setVisibility(s instanceof LoadState.Loading ? View.VISIBLE : View.GONE);
        h.btn.setVisibility(s instanceof LoadState.Error  ? View.VISIBLE : View.GONE);
    }

    static class VH extends RecyclerView.ViewHolder {
        android.widget.ProgressBar pb;
        android.widget.Button btn;
        VH(View v, OnRetry r) {
            super(v);
            pb  = v.findViewById(R.id.progressBar);
            btn = v.findViewById(R.id.btnRetry);
            btn.setOnClickListener(bv -> r.retry());
        }
    }
}
