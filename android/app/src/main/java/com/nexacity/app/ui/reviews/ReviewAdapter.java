package com.nexacity.app.ui.reviews;
import android.os.Bundle;
import android.view.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.*;
import com.nexacity.app.R;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.model.*;
import com.nexacity.app.upload.ImageUploadManager;
import retrofit2.*;
import java.util.*;

public class ReviewAdapter extends ListAdapter<ReviewModel, ReviewAdapter.VH> {

    ReviewAdapter() {
        super(new DiffUtil.ItemCallback<ReviewModel>() {
            @Override public boolean areItemsTheSame(@NonNull ReviewModel a, @NonNull ReviewModel b) { return a.id == b.id; }
            @Override public boolean areContentsTheSame(@NonNull ReviewModel a, @NonNull ReviewModel b) { return a.rating == b.rating && Objects.equals(a.text, b.text); }
        });
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext())
            .inflate(R.layout.item_review, p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        ReviewModel rv = getItem(pos);
        h.tvName.setText(rv.author != null ? rv.author.name : "Пользователь");
        h.tvText.setText(rv.text);
        h.tvDate.setText(String.valueOf(rv.createdAt));
        h.ratingBar.setRating(rv.rating);
        h.ratingBar.setIsIndicator(true);
        if (rv.author != null) {
            com.bumptech.glide.Glide.with(h.ivAvatar)
                .load(rv.author.avatarUrl)
                .placeholder(R.drawable.ic_avatar_placeholder)
                .circleCrop().into(h.ivAvatar);
        }
    }

    static class VH extends RecyclerView.ViewHolder {
        android.widget.ImageView ivAvatar;
        android.widget.TextView  tvName, tvText, tvDate;
        android.widget.RatingBar ratingBar;
        VH(View v) {
            super(v);
            ivAvatar  = v.findViewById(R.id.ivReviewAvatar);
            tvName    = v.findViewById(R.id.tvReviewAuthor);
            tvText    = v.findViewById(R.id.tvReviewText);
            tvDate    = v.findViewById(R.id.tvReviewDate);
            ratingBar = v.findViewById(R.id.ratingBarReview);
        }
    }
}
