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

public class StoriesAdapter extends ListAdapter<StoryPreview, StoriesAdapter.VH> {

    interface OnClick { void onClick(StoryPreview s); }
    private final OnClick onStoryClick;

    StoriesAdapter(OnClick c) {
        super(new DiffUtil.ItemCallback<StoryPreview>() {
            @Override public boolean areItemsTheSame(@NonNull StoryPreview a, @NonNull StoryPreview b) { return a.userId == b.userId; }
            @Override public boolean areContentsTheSame(@NonNull StoryPreview a, @NonNull StoryPreview b) { return a.hasNew == b.hasNew; }
        });
        this.onStoryClick = c;
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext())
            .inflate(R.layout.item_story, p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        StoryPreview s = getItem(pos);
        h.tvName.setText(s.userName);

        // Кольцо: синее если непросмотрено, серое если просмотрено
        h.ringView.setBackgroundResource(s.hasNew
            ? R.drawable.bg_story_ring_unseen
            : R.drawable.bg_story_ring_seen);

        Glide.with(h.ivAvatar)
            .load(s.userAvatarUrl)
            .placeholder(R.drawable.ic_avatar_placeholder)
            .circleCrop().into(h.ivAvatar);

        h.itemView.setOnClickListener(v -> onStoryClick.onClick(s));
    }

    static class VH extends RecyclerView.ViewHolder {
        android.widget.ImageView ivAvatar;
        android.widget.TextView  tvName;
        android.view.View        ringView;
        VH(View v) {
            super(v);
            ivAvatar = v.findViewById(R.id.ivStoryAvatar);
            tvName   = v.findViewById(R.id.tvStoryName);
            ringView = v.findViewById(R.id.ringUnseen);
        }
    }
}

// ════════════════════════════════════════════════════════
// FeedPagingAdapter — Paging 3 лента постов
// ════════════════════════════════════════════════════════
