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

public class EventPhotoAdapter extends androidx.recyclerview.widget.RecyclerView.Adapter<EventPhotoAdapter.VH> {
    private final List<String> urls;
    EventPhotoAdapter(List<String> urls) { this.urls = urls; }
    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        android.widget.ImageView iv = new android.widget.ImageView(p.getContext());
        iv.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        iv.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
        return new VH(iv);
    }
    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        Glide.with(h.iv).load(urls.get(pos)).centerCrop().into(h.iv);
    }
    @Override public int getItemCount() { return urls.size(); }
    static class VH extends androidx.recyclerview.widget.RecyclerView.ViewHolder {
        android.widget.ImageView iv;
        VH(android.widget.ImageView iv) { super(iv); this.iv = iv; }
    }
}
