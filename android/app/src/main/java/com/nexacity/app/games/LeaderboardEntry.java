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

public class LeaderboardEntry {
    public long   userId;
    public String userName, avatarUrl;
    public int    totalCoins, rank;
}
