package com.nexacity.app.ui.social;
import android.os.Bundle;
import android.view.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import com.nexacity.app.R;
public class SocialFragment extends Fragment {
    @Override public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        return i.inflate(R.layout.fragment_social_feed, c, false);
    }
}