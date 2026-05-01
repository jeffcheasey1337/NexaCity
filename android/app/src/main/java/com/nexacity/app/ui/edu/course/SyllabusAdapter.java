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

public class SyllabusAdapter extends RecyclerView.Adapter<SyllabusAdapter.VH> {

    interface OnLessonClick { void onClick(LessonModel lesson); }

    private final List<LessonModel> lessons;
    private final OnLessonClick onLessonClick;
    private final android.content.Context ctx;
    private final Set<Integer> expanded = new HashSet<>();

    SyllabusAdapter(List<LessonModel> lessons, OnLessonClick click,
                     android.content.Context ctx) {
        this.lessons = lessons; this.onLessonClick = click; this.ctx = ctx;
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(ctx)
            .inflate(R.layout.item_lesson_row, p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        LessonModel lesson = lessons.get(pos);
        h.tvNumber.setText(String.valueOf(pos + 1));
        h.tvTitle.setText(lesson.title);
        h.tvDuration.setText(lesson.durationMin + " мин");

        boolean isExpanded = expanded.contains(pos);
        h.tvDescription.setVisibility(isExpanded ? View.VISIBLE : View.GONE);
        h.tvDescription.setText(lesson.description);
        h.ivArrow.setRotation(isExpanded ? 180f : 0f);

        // Статус урока (пройден / текущий / заблокирован)
        if (lesson.isCompleted) {
            h.ivStatus.setImageResource(R.drawable.ic_check_circle);
            h.ivStatus.setColorFilter(ctx.getColor(R.color.nexaGreen));
        } else if (lesson.isAvailable) {
            h.ivStatus.setImageResource(R.drawable.ic_play_circle);
            h.ivStatus.setColorFilter(ctx.getColor(R.color.nexaBlue));
        } else {
            h.ivStatus.setImageResource(R.drawable.ic_lock);
            h.ivStatus.setColorFilter(ctx.getColor(R.color.textTertiary));
        }

        h.itemView.setOnClickListener(v -> {
            // Expand/collapse описание
            int p2 = h.getAdapterPosition();
            if (expanded.contains(p2)) expanded.remove(p2);
            else expanded.add(p2);
            notifyItemChanged(p2);
        });

        h.btnOpen.setVisibility(lesson.isAvailable ? View.VISIBLE : View.GONE);
        h.btnOpen.setOnClickListener(v -> onLessonClick.onClick(lesson));
    }

    @Override public int getItemCount() { return lessons.size(); }

    static class VH extends RecyclerView.ViewHolder {
        android.widget.TextView  tvNumber, tvTitle, tvDuration, tvDescription;
        android.widget.ImageView ivStatus, ivArrow;
        android.widget.Button    btnOpen;
        VH(View v) {
            super(v);
            tvNumber     = v.findViewById(R.id.tvLessonNum);
            tvTitle      = v.findViewById(R.id.tvLessonTitle);
            tvDuration   = v.findViewById(R.id.tvLessonDuration);
            tvDescription= v.findViewById(R.id.tvLessonDesc);
            ivStatus     = v.findViewById(R.id.ivLessonStatus);
            ivArrow      = v.findViewById(R.id.ivLessonArrow);
            btnOpen      = v.findViewById(R.id.btnOpenLesson);
        }
    }
}

// ════════════════════════════════════════════════════════
// CourseReviewAdapter
// ════════════════════════════════════════════════════════
