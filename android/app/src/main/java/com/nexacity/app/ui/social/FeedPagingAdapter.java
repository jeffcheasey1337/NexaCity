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

public class FeedPagingAdapter extends PagingDataAdapter<PostModel, FeedPagingAdapter.VH> {

    interface OnLike    { void like(PostModel p); }
    interface OnComment { void comment(PostModel p); }
    interface OnProfile { void open(long userId); }

    private final OnLike    onLike;
    private final OnComment onComment;
    private final OnProfile onProfile;

    FeedPagingAdapter(OnLike l, OnComment c, OnProfile p) {
        super(new DiffUtil.ItemCallback<PostModel>() {
            @Override public boolean areItemsTheSame(@NonNull PostModel a, @NonNull PostModel b) { return a.id == b.id; }
            @Override public boolean areContentsTheSame(@NonNull PostModel a, @NonNull PostModel b) {
                return a.likeCount == b.likeCount && a.isLikedByMe == b.isLikedByMe;
            }
        });
        onLike = l; onComment = c; onProfile = p;
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int t) {
        return new VH(LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_post, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        PostModel post = getItem(pos);
        if (post == null) return;

        h.tvText.setText(post.text);
        h.tvLikes.setText(String.valueOf(post.likeCount));
        h.tvComments.setText(String.valueOf(post.commentCount));
        h.tvTime.setText(post.timeAgo);

        // Лайк
        h.btnLike.setSelected(post.isLikedByMe);
        h.btnLike.setOnClickListener(v -> {
            onLike.like(post);
            animateLikeButton(h.btnLike);
        });

        // Double-tap лайк
        h.ivMedia.setOnClickListener(new DoubleTapListener(
            () -> {
                if (!post.isLikedByMe) {
                    onLike.like(post);
                    showHeartAnimation(h.layoutPost);
                }
            },
            () -> {} // single tap — ничего
        ));

        // Аватар → профиль
        if (post.author != null) {
            h.tvAuthor.setText(post.author.name);
            Glide.with(h.ivAvatar)
                .load(post.author.avatarUrl)
                .placeholder(R.drawable.ic_avatar_placeholder)
                .circleCrop().into(h.ivAvatar);
            h.ivAvatar.setOnClickListener(v -> onProfile.open(post.author.id));
            h.tvAuthor.setOnClickListener(v -> onProfile.open(post.author.id));
        }

        // Медиа
        if (post.mediaUrls != null && !post.mediaUrls.isEmpty()) {
            h.ivMedia.setVisibility(View.VISIBLE);
            Glide.with(h.ivMedia).load(post.mediaUrls.get(0))
                .centerCrop().into(h.ivMedia);
        } else {
            h.ivMedia.setVisibility(View.GONE);
        }

        h.btnComment.setOnClickListener(v -> onComment.comment(post));
    }

    // Анимация кнопки лайка
    private void animateLikeButton(View btn) {
        AnimatorSet set = new AnimatorSet();
        set.playSequentially(
            ObjectAnimator.ofFloat(btn, "scaleX", 1f, 1.35f),
            ObjectAnimator.ofFloat(btn, "scaleX", 1.35f, 1f)
        );
        set.setDuration(300);
        set.start();
    }

    // Анимация сердечка при double-tap
    private void showHeartAnimation(View container) {
        android.widget.ImageView heart = new android.widget.ImageView(container.getContext());
        heart.setImageResource(R.drawable.ic_heart_filled);
        heart.setLayoutParams(new android.widget.FrameLayout.LayoutParams(120, 120,
            android.view.Gravity.CENTER));
        if (container instanceof android.widget.FrameLayout) {
            ((android.widget.FrameLayout) container).addView(heart);
        }
        AnimatorSet set = new AnimatorSet();
        set.playTogether(
            ObjectAnimator.ofFloat(heart, "scaleX", 0f, 1.2f, 1f),
            ObjectAnimator.ofFloat(heart, "scaleY", 0f, 1.2f, 1f),
            ObjectAnimator.ofFloat(heart, "alpha",  0f, 1f,   1f)
        );
        set.setDuration(400);
        set.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator a) {
                heart.animate().alpha(0f).setDuration(300)
                    .withEndAction(() -> {
                        if (container instanceof android.widget.FrameLayout)
                            ((android.widget.FrameLayout) container).removeView(heart);
                    }).start();
            }
        });
        set.start();
    }

    static class VH extends RecyclerView.ViewHolder {
        android.widget.FrameLayout  layoutPost;
        android.widget.ImageView    ivAvatar, ivMedia, btnLike, btnComment;
        android.widget.TextView     tvAuthor, tvText, tvLikes, tvComments, tvTime;
        VH(View v) {
            super(v);
            layoutPost  = v.findViewById(R.id.layoutPost);
            ivAvatar    = v.findViewById(R.id.ivPostAvatar);
            ivMedia     = v.findViewById(R.id.ivPostMedia);
            btnLike     = v.findViewById(R.id.btnPostLike);
            btnComment  = v.findViewById(R.id.btnPostComment);
            tvAuthor    = v.findViewById(R.id.tvPostAuthor);
            tvText      = v.findViewById(R.id.tvPostText);
            tvLikes     = v.findViewById(R.id.tvPostLikes);
            tvComments  = v.findViewById(R.id.tvPostComments);
            tvTime      = v.findViewById(R.id.tvPostTime);
        }
    }
}

// Double-tap listener helper
