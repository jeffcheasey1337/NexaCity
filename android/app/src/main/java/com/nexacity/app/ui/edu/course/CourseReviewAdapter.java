package com.nexacity.app.ui.edu.course;
import android.os.Bundle;
import android.view.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.*;
import com.bumptech.glide.Glide;
import com.nexacity.app.R;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.databinding.FragmentCourseDetailBinding;
import com.nexacity.app.model.*;
import retrofit2.*;
import java.util.*;

public class CourseReviewAdapter extends RecyclerView.Adapter<CourseReviewAdapter.VH> {
    private final List<ReviewModel> items;
    CourseReviewAdapter(List<ReviewModel> items) { this.items = items; }
    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext())
            .inflate(R.layout.item_review, p, false));
    }
    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        ReviewModel r = items.get(pos);
        h.tvAuthor.setText(r.author != null ? r.author.name : "");
        h.tvText.setText(r.text);
        h.rating.setRating(r.rating);
        h.rating.setIsIndicator(true);
        if (r.author != null)
            Glide.with(h.ivAvatar).load(r.author.avatarUrl)
                .circleCrop().into(h.ivAvatar);
    }
    @Override public int getItemCount() { return Math.min(items.size(), 3); }
    static class VH extends RecyclerView.ViewHolder {
        android.widget.TextView  tvAuthor, tvText;
        android.widget.RatingBar rating;
        android.widget.ImageView ivAvatar;
        VH(View v) {
            super(v);
            tvAuthor = v.findViewById(R.id.tvReviewAuthor);
            tvText   = v.findViewById(R.id.tvReviewText);
            rating   = v.findViewById(R.id.ratingBarReview);
            ivAvatar = v.findViewById(R.id.ivReviewAvatar);
        }
    }
}
