package com.nexacity.app.ui.profile;
import android.os.Bundle;
import android.view.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.*;
import com.bumptech.glide.Glide;
import com.nexacity.app.R;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.databinding.FragmentProfileBinding;
import com.nexacity.app.model.*;
import com.nexacity.app.upload.*;
import com.nexacity.app.utils.SessionManager;
import retrofit2.*;
import java.util.List;

public class ProfilePostsAdapter extends RecyclerView.Adapter<ProfilePostsAdapter.VH> {
    interface OnClick { void onClick(PostModel p); }
    private final List<PostModel> items;
    private final OnClick onClick;
    ProfilePostsAdapter(List<PostModel> items, OnClick onClick) {
        this.items = items; this.onClick = onClick;
    }
    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        android.widget.ImageView iv = new android.widget.ImageView(p.getContext());
        int size = p.getMeasuredWidth() / 3;
        iv.setLayoutParams(new RecyclerView.LayoutParams(size > 0 ? size : 120, size > 0 ? size : 120));
        iv.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
        iv.setPadding(1, 1, 1, 1);
        return new VH(iv);
    }
    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        PostModel post = items.get(pos);
        String url = post.mediaUrls != null && !post.mediaUrls.isEmpty()
            ? post.mediaUrls.get(0) : null;
        if (url != null) Glide.with(h.iv).load(url).centerCrop().into(h.iv);
        else h.iv.setImageResource(R.drawable.ic_social);
        h.iv.setOnClickListener(v -> onClick.onClick(post));
    }
    @Override public int getItemCount() { return items.size(); }
    static class VH extends RecyclerView.ViewHolder {
        android.widget.ImageView iv;
        VH(android.widget.ImageView iv) { super(iv); this.iv = iv; }
    }
}
