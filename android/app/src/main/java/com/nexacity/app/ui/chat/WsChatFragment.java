package com.nexacity.app.ui.chat;
import android.os.Bundle;
import android.view.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.*;
import com.nexacity.app.R;
import com.nexacity.app.utils.SessionManager;
public class WsChatFragment extends Fragment {
    private ChatAdapter adapter;
    @Override public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        return i.inflate(R.layout.fragment_chat, c, false);
    }
    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        long myId = SessionManager.get(requireContext()).getUserId();
        adapter = new ChatAdapter(myId);
        RecyclerView rv = v.findViewById(R.id.rvMessages);
        if (rv != null) {
            rv.setLayoutManager(new LinearLayoutManager(requireContext()));
            rv.setAdapter(adapter);
        }
        android.widget.Button btnSend = v.findViewById(R.id.btnSend);
        android.widget.EditText etMsg = v.findViewById(R.id.etMessage);
        if (btnSend != null && etMsg != null) {
            btnSend.setOnClickListener(b -> {
                String text = etMsg.getText().toString().trim();
                if (!text.isEmpty()) etMsg.setText("");
            });
        }
    }
}