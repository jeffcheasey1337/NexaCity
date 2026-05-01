package com.nexacity.app.games.runner;
import android.os.Bundle;
import android.view.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import com.nexacity.app.R;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.model.ApiResponse;
import retrofit2.*;
public class NexaStackFragment extends Fragment {
    private View root;
    private int score = 0;
    @Override public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        root = i.inflate(R.layout.fragment_stack_game, c, false);
        return root;
    }
    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        android.widget.Button btnTap = v.findViewById(R.id.btnTap);
        android.widget.TextView tvScore = v.findViewById(R.id.tvScore);
        if (btnTap != null) btnTap.setOnClickListener(btn -> {
            score++;
            if (tvScore != null) tvScore.setText(String.valueOf(score));
        });
    }
    private void submitScore() {
        GameScoreRequest req = new GameScoreRequest();
        req.gameType = "STACK"; req.score = score; req.coinsEarned = score / 10;
        RetrofitClient.api().submitGameScore(req).enqueue(new Callback<ApiResponse<GameScoreResult>>() {
            @Override public void onResponse(Call<ApiResponse<GameScoreResult>> c, Response<ApiResponse<GameScoreResult>> r) {}
            @Override public void onFailure(Call<ApiResponse<GameScoreResult>> c, Throwable t) {}
        });
    }
    @Override public void onDestroyView() { submitScore(); super.onDestroyView(); root = null; }
}