package com.nexacity.app.adapter;
import android.view.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.*;
import com.bumptech.glide.Glide;
import com.nexacity.app.R;
import com.nexacity.app.model.*;
import java.util.List;

public class PostAdapter extends ListAdapter<PostModel, PostAdapter.VH> {

    public interface OnLike    { void onLike(PostModel p); }
    public interface OnComment { void onComment(PostModel p); }
    public interface OnProfile { void onProfile(long userId); }

    private final OnLike onLike; private final OnComment onComment; private final OnProfile onProfile;

    PostAdapter(OnLike onLike, OnComment onComment, OnProfile onProfile) {
        super(new DiffUtil.ItemCallback<PostModel>() {
            @Override public boolean areItemsTheSame(@NonNull PostModel a, @NonNull PostModel b) { return a.id == b.id; }
            @Override public boolean areContentsTheSame(@NonNull PostModel a, @NonNull PostModel b) {
                return a.likeCount == b.likeCount && a.isLikedByMe == b.isLikedByMe;
            }
        });
        this.onLike = onLike; this.onComment = onComment; this.onProfile = onProfile;
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_post, p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        PostModel p = getItem(pos);
        h.tvText.setText(p.text);
        h.tvLikes.setText(String.valueOf(p.likeCount));
        h.tvComments.setText(String.valueOf(p.commentCount));

        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("d MMM HH:mm",
            new java.util.Locale("ru"));
        h.tvTime.setText(sdf.format(new java.util.Date(p.createdAt)));

        if (p.author != null) {
            h.tvAuthorName.setText(p.author.name);
            Glide.with(h.ivAvatar).load(p.author.avatarUrl)
                .placeholder(R.drawable.ic_avatar_placeholder).circleCrop().into(h.ivAvatar);
            h.ivAvatar.setOnClickListener(v -> onProfile.onProfile(p.authorId));
        }

        h.btnLike.setSelected(p.isLikedByMe);
        h.btnLike.setOnClickListener(v -> onLike.onLike(p));
        h.btnComment.setOnClickListener(v -> onComment.onComment(p));

        // Media
        if (p.mediaUrls != null && !p.mediaUrls.isEmpty()) {
            h.ivMedia.setVisibility(View.VISIBLE);
            Glide.with(h.ivMedia).load(p.mediaUrls.get(0)).into(h.ivMedia);
        } else {
            h.ivMedia.setVisibility(View.GONE);
        }
    }

    static class VH extends RecyclerView.ViewHolder {
        de.hdodenhof.circleimageview.CircleImageView ivAvatar;
        android.widget.ImageView  ivMedia;
        android.widget.TextView   tvAuthorName, tvText, tvTime, tvLikes, tvComments;
        android.widget.ImageButton btnLike, btnComment;
        VH(View v) {
            super(v);
            ivAvatar      = v.findViewById(R.id.ivPostAvatar);
            ivMedia       = v.findViewById(R.id.ivPostMedia);
            tvAuthorName  = v.findViewById(R.id.tvPostAuthor);
            tvText        = v.findViewById(R.id.tvPostText);
            tvTime        = v.findViewById(R.id.tvPostTime);
            tvLikes       = v.findViewById(R.id.tvPostLikes);
            tvComments    = v.findViewById(R.id.tvPostComments);
            btnLike       = v.findViewById(R.id.btnLike);
            btnComment    = v.findViewById(R.id.btnComment);
        }
    }
}

// ════════════════════════════════════════════════════════
// RentalAdapter
// ════════════════════════════════════════════════════════
