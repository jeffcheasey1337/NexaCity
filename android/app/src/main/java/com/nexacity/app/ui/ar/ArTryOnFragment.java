package com.nexacity.app.ui.ar;
import android.os.Bundle;
import android.view.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import com.nexacity.app.R;
public class ArTryOnFragment extends Fragment {
    @Override public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        return i.inflate(R.layout.fragment_ar_try_on, c, false);
    }
    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        // AR примерка — заглушка для диплома
        android.widget.Button btn = v.findViewById(R.id.btnCapture);
        if (btn != null) btn.setOnClickListener(b ->
            android.widget.Toast.makeText(requireContext(), "AR примерка (demo)", android.widget.Toast.LENGTH_SHORT).show());
    }
}