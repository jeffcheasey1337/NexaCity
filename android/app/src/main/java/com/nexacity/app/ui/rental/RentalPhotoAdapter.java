package com.nexacity.app.ui.rental;
import android.os.Bundle;
import android.view.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.viewpager2.widget.ViewPager2;
import com.bumptech.glide.Glide;
import com.google.android.gms.maps.*;
import com.google.android.gms.maps.model.*;
import com.google.android.material.datepicker.*;
import com.nexacity.app.R;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.databinding.FragmentRentalDetailBinding;
import com.nexacity.app.model.*;
import com.nexacity.app.utils.SessionManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;

public class RentalPhotoAdapter extends androidx.recyclerview.widget.RecyclerView.Adapter<RentalPhotoAdapter.VH> {
    private final java.util.List<String> urls;
    RentalPhotoAdapter(java.util.List<String> urls) { this.urls = urls; }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        android.widget.ImageView iv = new android.widget.ImageView(p.getContext());
        iv.setLayoutParams(new ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        iv.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
        return new VH(iv);
    }

    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        Glide.with(h.iv).load(urls.get(pos))
            .placeholder(R.drawable.ic_rental_placeholder).into(h.iv);
    }

    @Override public int getItemCount() { return urls.size(); }

    static class VH extends androidx.recyclerview.widget.RecyclerView.ViewHolder {
        android.widget.ImageView iv;
        VH(android.widget.ImageView iv) { super(iv); this.iv = iv; }
    }
}
