package com.nexacity.app.adapter;
import android.view.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.*;
import com.bumptech.glide.Glide;
import com.nexacity.app.R;
import com.nexacity.app.model.*;
import java.util.List;

public class CourseAdapter extends ListAdapter<CourseModel, CourseAdapter.VH> {

    public interface OnClick { void onClick(CourseModel c); }
    private final OnClick onClick;

    CourseAdapter(OnClick onClick) {
        super(new DiffUtil.ItemCallback<CourseModel>() {
            @Override public boolean areItemsTheSame(@NonNull CourseModel a, @NonNull CourseModel b) { return a.id == b.id; }
            @Override public boolean areContentsTheSame(@NonNull CourseModel a, @NonNull CourseModel b) { return a.progressPercent == b.progressPercent; }
        });
        this.onClick = onClick;
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_course, p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        CourseModel c = getItem(pos);
        h.tvTitle.setText(c.title);
        h.tvAuthor.setText(c.author != null ? c.author.name : "");
        h.tvLevel.setText(c.level);
        h.tvDuration.setText(c.durationMinutes / 60 + " ч");
        h.tvRating.setText(String.valueOf(c.rating));
        h.tvPrice.setText(c.isFree ? "Бесплатно" : (int)c.price + " ₽");
        h.tvPrice.setTextColor(h.itemView.getContext().getColor(
            c.isFree ? R.color.nexaGreen : R.color.textPrimary));

        if (c.isEnrolled) {
            h.progressBar.setVisibility(View.VISIBLE);
            h.progressBar.setProgress(c.progressPercent);
            h.tvProgress.setVisibility(View.VISIBLE);
            h.tvProgress.setText(c.progressPercent + "%");
        } else {
            h.progressBar.setVisibility(View.GONE);
            h.tvProgress.setVisibility(View.GONE);
        }

        Glide.with(h.ivCover).load(c.imageUrl).placeholder(R.drawable.ic_course_placeholder).into(h.ivCover);
        h.itemView.setOnClickListener(v -> onClick.onClick(c));
    }

    static class VH extends RecyclerView.ViewHolder {
        android.widget.ImageView ivCover;
        android.widget.TextView  tvTitle, tvAuthor, tvLevel, tvDuration, tvRating, tvPrice, tvProgress;
        android.widget.ProgressBar progressBar;
        VH(View v) {
            super(v);
            ivCover     = v.findViewById(R.id.ivCourseCover);
            tvTitle     = v.findViewById(R.id.tvCourseTitle);
            tvAuthor    = v.findViewById(R.id.tvCourseAuthor);
            tvLevel     = v.findViewById(R.id.tvCourseLevel);
            tvDuration  = v.findViewById(R.id.tvCourseDuration);
            tvRating    = v.findViewById(R.id.tvCourseRating);
            tvPrice     = v.findViewById(R.id.tvCoursePrice);
            tvProgress  = v.findViewById(R.id.tvCourseProgress);
            progressBar = v.findViewById(R.id.progressCourse);
        }
    }
}

// ════════════════════════════════════════════════════════
// PostAdapter — social feed
// ════════════════════════════════════════════════════════
