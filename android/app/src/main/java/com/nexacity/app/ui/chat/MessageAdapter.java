package com.nexacity.app.ui.chat;
import android.view.*;
import androidx.annotation.*;
import androidx.recyclerview.widget.*;
import com.nexacity.app.R;
import com.nexacity.app.model.MessageModel;
public class MessageAdapter extends ListAdapter<MessageModel, MessageAdapter.VH> {
    private final long myUserId;
    public MessageAdapter(long myUserId) {
        super(new DiffUtil.ItemCallback<MessageModel>() {
            @Override public boolean areItemsTheSame(@NonNull MessageModel a, @NonNull MessageModel b) { return a.id == b.id; }
            @Override public boolean areContentsTheSame(@NonNull MessageModel a, @NonNull MessageModel b) { return a.isRead == b.isRead; }
        });
        this.myUserId = myUserId;
    }
    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_message, p, false));
    }
    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        MessageModel m = getItem(pos);
        h.tvText.setText(m.text);
        boolean mine = m.senderId == myUserId;
        h.tvText.setTextAlignment(mine ? View.TEXT_ALIGNMENT_TEXT_END : View.TEXT_ALIGNMENT_TEXT_START);
    }
    @Override public int getItemCount() { return getCurrentList().size(); }
    static class VH extends RecyclerView.ViewHolder {
        android.widget.TextView tvText;
        VH(View v) { super(v); tvText = v.findViewById(R.id.tvMessageText); }
    }
}