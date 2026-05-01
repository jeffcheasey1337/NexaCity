package com.nexacity.app.ui.events;
import android.os.Bundle;
import android.os.*;
import android.view.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.viewpager2.widget.ViewPager2;
import com.bumptech.glide.Glide;
import com.google.android.gms.maps.*;
import com.google.android.gms.maps.model.*;
import com.nexacity.app.R;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.databinding.FragmentEventDetailBinding;
import com.nexacity.app.model.*;
import com.nexacity.app.share.ShareManager;
import retrofit2.*;
import java.text.*;
import java.util.*;

public class ArtistAdapter extends androidx.recyclerview.widget.RecyclerView.Adapter<ArtistAdapter.VH> {
    private final List<ArtistModel> items;
    ArtistAdapter(List<ArtistModel> items) { this.items = items; }
    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_artist, p, false));
    }
    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        ArtistModel a = items.get(pos);
        h.tvName.setText(a.name);
        Glide.with(h.ivPhoto).load(a.photoUrl).circleCrop()
            .placeholder(R.drawable.ic_avatar_placeholder).into(h.ivPhoto);
    }
    @Override public int getItemCount() { return items.size(); }
    static class VH extends androidx.recyclerview.widget.RecyclerView.ViewHolder {
        android.widget.TextView tvName; android.widget.ImageView ivPhoto;
        VH(View v) { super(v); tvName = v.findViewById(R.id.tvArtistName); ivPhoto = v.findViewById(R.id.ivArtistPhoto); }
    }
}

// ── ProgramAdapter ────────────────────────────────────
