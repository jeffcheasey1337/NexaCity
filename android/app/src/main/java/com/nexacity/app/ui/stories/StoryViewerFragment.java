package com.nexacity.app.ui.stories;
import android.os.Bundle;
import android.view.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import com.nexacity.app.R;
public class StoryViewerFragment extends Fragment {
    private View root;
    @Override public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        root = i.inflate(R.layout.fragment_story_viewer, c, false);
        return root;
    }
    @Override public void onDestroyView() { super.onDestroyView(); root = null; }
}