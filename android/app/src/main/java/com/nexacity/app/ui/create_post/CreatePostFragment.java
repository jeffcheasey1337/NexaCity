package com.nexacity.app.ui.create_post;
import android.os.Bundle;
import android.view.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import com.nexacity.app.R;
public class CreatePostFragment extends Fragment {
    @Override public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        return i.inflate(R.layout.fragment_create_post, c, false);
    }
    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        android.widget.Button btnPost = v.findViewById(R.id.btnPost);
        android.widget.EditText etContent = v.findViewById(R.id.etContent);
        if (btnPost != null) btnPost.setOnClickListener(b -> {
            if (etContent != null && !etContent.getText().toString().trim().isEmpty()) {
                requireActivity().onBackPressed();
            }
        });
    }
}