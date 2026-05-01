package com.nexacity.app.ui.events;
import android.os.Bundle;
import android.view.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import com.nexacity.app.R;
public class EventDetailFragment extends Fragment {
    @Override public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        return i.inflate(R.layout.fragment_event_detail, c, false);
    }
}