package com.nexacity.app.ui.profile;
import android.content.Intent;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import com.bumptech.glide.Glide;
import com.nexacity.app.R;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.model.*;
import com.nexacity.app.ui.auth.LoginActivity;
import com.nexacity.app.utils.SessionManager;
import retrofit2.*;
public class ProfileFragment extends Fragment {
    @Override public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        return i.inflate(R.layout.fragment_profile, c, false);
    }
    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        TextView tvName = v.findViewById(R.id.tvProfileName);
        TextView tvEmail = v.findViewById(R.id.tvProfileEmail);
        TextView tvLevel = v.findViewById(R.id.tvProfileLevel);
        TextView tvCoins = v.findViewById(R.id.tvProfileCoins);
        ImageView ivAvatar = v.findViewById(R.id.ivProfileAvatar);
        Button btnLogout = v.findViewById(R.id.btnLogout);
        // Загрузить профиль
        RetrofitClient.api().getMe().enqueue(new Callback<ApiResponse<UserModel>>() {
            @Override public void onResponse(Call<ApiResponse<UserModel>> c, Response<ApiResponse<UserModel>> r) {
                if (r.isSuccessful() && r.body() != null && r.body().data != null) {
                    UserModel u = r.body().data;
                    if (tvName != null) tvName.setText(u.name != null ? u.name : "User");
                    if (tvEmail != null) tvEmail.setText(u.email);
                    if (tvLevel != null) tvLevel.setText("Level " + u.level);
                    if (tvCoins != null) tvCoins.setText(u.nexaCoins + " NexaCoins");
                    if (ivAvatar != null && u.avatarUrl != null)
                        Glide.with(requireContext()).load(u.avatarUrl).circleCrop().into(ivAvatar);
                }
            }
            @Override public void onFailure(Call<ApiResponse<UserModel>> c, Throwable t) {}
        });
        if (btnLogout != null) btnLogout.setOnClickListener(b -> {
            SessionManager.get(requireContext()).clear();
            startActivity(new Intent(requireContext(), LoginActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK));
        });
    }
}