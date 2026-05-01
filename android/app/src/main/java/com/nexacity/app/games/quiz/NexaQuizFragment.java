package com.nexacity.app.games.quiz;
import android.os.Bundle;
import android.view.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import com.nexacity.app.R;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.games.runner.GameScoreRequest;
import com.nexacity.app.games.runner.GameScoreResult;
import com.nexacity.app.model.ApiResponse;
import retrofit2.*;
public class NexaQuizFragment extends Fragment {
    private View root;
    private int score = 0;
    @Override public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        root = i.inflate(R.layout.fragment_quiz_game, c, false);
        return root;
    }
    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        android.widget.Button btnA = v.findViewById(R.id.btnA);
        if (btnA != null) btnA.setOnClickListener(b -> score += 10);
    }
    private void submitScore() {
        GameScoreRequest req = new GameScoreRequest();
        req.gameType = "QUIZ"; req.score = score; req.coinsEarned = score / 5;
        RetrofitClient.api().submitGameScore(req).enqueue(new Callback<ApiResponse<GameScoreResult>>() {
            @Override public void onResponse(Call<ApiResponse<GameScoreResult>> c, Response<ApiResponse<GameScoreResult>> r) {}
            @Override public void onFailure(Call<ApiResponse<GameScoreResult>> c, Throwable t) {}
        });
    }
    @Override public void onDestroyView() { submitScore(); super.onDestroyView(); root = null; }
}