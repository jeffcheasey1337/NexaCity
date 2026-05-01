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

public class GameCardAdapter extends RecyclerView.Adapter<GameCardAdapter.VH> {
    interface OnClick { void click(GameInfo g); }
    private final GameInfo[] items;
    private final OnClick onClick;
    GameCardAdapter(GameInfo[] items, OnClick onClick) {
        this.items = items; this.onClick = onClick;
    }
    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext())
            .inflate(R.layout.item_game_card, p, false));
    }
    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        GameInfo g = items[pos];
        h.tvName.setText(g.name);
        h.tvDesc.setText(g.description);
        h.ivIcon.setImageResource(g.icon);
        h.tvDifficulty.setText(g.difficulty.equals("EASY") ? "Простая" : "Средняя");
        h.tvDifficulty.setTextColor(h.itemView.getContext().getColor(
            g.difficulty.equals("EASY") ? R.color.nexaGreen : R.color.nexaOrange));
        // Максимальная награда
        h.tvMaxReward.setText("до +" + g.rewards[g.rewards.length-1] + " монет");
        h.btnPlay.setOnClickListener(v -> onClick.click(g));
    }
    @Override public int getItemCount() { return items.length; }
    static class VH extends RecyclerView.ViewHolder {
        android.widget.TextView  tvName, tvDesc, tvDifficulty, tvMaxReward;
        android.widget.ImageView ivIcon;
        android.widget.Button    btnPlay;
        VH(View v) {
            super(v);
            tvName      = v.findViewById(R.id.tvGameName);
            tvDesc      = v.findViewById(R.id.tvGameDesc);
            tvDifficulty= v.findViewById(R.id.tvGameDifficulty);
            tvMaxReward = v.findViewById(R.id.tvGameReward);
            ivIcon      = v.findViewById(R.id.ivGameIcon);
            btnPlay     = v.findViewById(R.id.btnPlayGame);
        }
    }
}

// ════════════════════════════════════════════════════════
// LeaderboardAdapter
// ════════════════════════════════════════════════════════
