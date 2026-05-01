package com.nexacity.app.ui.chat;
import android.view.*;
import androidx.annotation.*;
import androidx.recyclerview.widget.*;
import com.nexacity.app.R;
import com.nexacity.app.model.MessageModel;
public class ChatAdapter extends ListAdapter<MessageModel, ChatAdapter.VH> {
    private final long myUserId;
    public ChatAdapter(long myUserId) {
        super(new DiffUtil.ItemCallback<MessageModel>() {
            @Override public boolean areItemsTheSame(@NonNull MessageModel a, @NonNull MessageModel b) { return a.id == b.id; }
            @Override public boolean areContentsTheSame(@NonNull MessageModel a, @NonNull MessageModel b) { return a.isRead == b.isRead; }
        });
        this.myUserId = myUserId;
    }
    @Override public int getItemViewType(int pos) { return getItem(pos).senderId == myUserId ? 1 : 0; }
    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        int layout = t == 1 ? R.layout.item_message_out : R.layout.item_message_in;
        return new VH(LayoutInflater.from(p.getContext()).inflate(layout, p, false));
    }
    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        MessageModel m = getItem(pos);
        if (h.tvText != null) h.tvText.setText(m.text != null ? m.text : "");
    }
    @Override public int getItemCount() { return getCurrentList().size(); }
    static class VH extends RecyclerView.ViewHolder {
        android.widget.TextView tvText, tvTime;
        VH(View v) { super(v);
            tvText = v.findViewById(R.id.tvMsgText);
            tvTime = v.findViewById(R.id.tvMsgTime);
        }
    }
}