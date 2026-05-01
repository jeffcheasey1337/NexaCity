package com.nexacity.app.games;
import android.os.Bundle;
import android.view.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.*;
import com.bumptech.glide.Glide;
import com.nexacity.app.R;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.model.*;
import com.nexacity.app.utils.SessionManager;
import retrofit2.*;
import java.util.*;

public class LeaderboardAdapter extends RecyclerView.Adapter<LeaderboardAdapter.VH> {
    private final List<LeaderboardEntry> items;
    private final long myUserId;
    LeaderboardAdapter(List<LeaderboardEntry> items, long myUserId) {
        this.items = items; this.myUserId = myUserId;
    }
    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext())
            .inflate(R.layout.item_leaderboard, p, false));
    }
    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        LeaderboardEntry e = items.get(pos);
        h.tvRank.setText("#" + (pos + 1));
        h.tvName.setText(e.userName);
        h.tvScore.setText(e.totalCoins + " монет");
        Glide.with(h.ivAvatar).load(e.avatarUrl)
            .placeholder(R.drawable.ic_avatar_placeholder)
            .circleCrop().into(h.ivAvatar);
        // Подсветить своё место
        h.itemView.setBackgroundColor(e.userId == myUserId
            ? h.itemView.getContext().getColor(R.color.nexaBlue) & 0x22FFFFFF
            : 0);
        // Медали для топ-3
        h.tvMedal.setText(pos == 0 ? "🥇" : pos == 1 ? "🥈" : pos == 2 ? "🥉" : "");
    }
    @Override public int getItemCount() { return items.size(); }
    static class VH extends RecyclerView.ViewHolder {
        android.widget.TextView  tvRank, tvName, tvScore, tvMedal;
        android.widget.ImageView ivAvatar;
        VH(View v) {
            super(v);
            tvRank   = v.findViewById(R.id.tvLeaderRank);
            tvName   = v.findViewById(R.id.tvLeaderName);
            tvScore  = v.findViewById(R.id.tvLeaderScore);
            tvMedal  = v.findViewById(R.id.tvLeaderMedal);
            ivAvatar = v.findViewById(R.id.ivLeaderAvatar);
        }
    }
}

// ── DTOs ─────────────────────────────────────────────
