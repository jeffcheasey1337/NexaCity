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

public class DoubleTapListener implements View.OnClickListener {
    private static final long DOUBLE_TAP_TIMEOUT = 300;
    private final Runnable onDoubleTap, onSingleTap;
    private int tapCount = 0;
    private final android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());

    DoubleTapListener(Runnable onDoubleTap, Runnable onSingleTap) {
        this.onDoubleTap = onDoubleTap;
        this.onSingleTap = onSingleTap;
    }

    @Override public void onClick(View v) {
        tapCount++;
        if (tapCount == 1) {
            handler.postDelayed(() -> {
                if (tapCount == 1) onSingleTap.run();
                tapCount = 0;
            }, DOUBLE_TAP_TIMEOUT);
        } else if (tapCount == 2) {
            handler.removeCallbacksAndMessages(null);
            onDoubleTap.run();
            tapCount = 0;
        }
    }
}

// LoadState footer для постов
