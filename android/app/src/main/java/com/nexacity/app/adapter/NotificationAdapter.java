package com.nexacity.app.adapter;
import android.view.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.*;
import com.bumptech.glide.Glide;
import com.nexacity.app.R;
import com.nexacity.app.model.*;
import java.util.List;

public class NotificationAdapter extends ListAdapter<com.nexacity.app.model.NotificationModel, NotificationAdapter.VH> {

    public interface OnClick { void onClick(NotificationModel n); }
    private final OnClick onClick;

    public NotificationAdapter(OnClick onClick) {
        super(new DiffUtil.ItemCallback<NotificationModel>() {
            @Override public boolean areItemsTheSame(@NonNull NotificationModel a, @NonNull NotificationModel b) { return a.id == b.id; }
            @Override public boolean areContentsTheSame(@NonNull NotificationModel a, @NonNull NotificationModel b) { return a.isRead == b.isRead; }
        });
        this.onClick = onClick;
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_notification, p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        NotificationModel n = getItem(pos);
        h.tvTitle.setText(n.title);
        h.tvBody.setText(n.body);
        h.itemView.setAlpha(n.isRead ? 0.6f : 1.0f);

        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("d MMM HH:mm",
            new java.util.Locale("ru"));
        h.tvTime.setText(sdf.format(new java.util.Date(n.createdAt)));
        h.itemView.setOnClickListener(v -> onClick.onClick(n));
    }

    static class VH extends RecyclerView.ViewHolder {
        android.widget.TextView tvTitle, tvBody, tvTime;
        VH(View v) {
            super(v);
            tvTitle = v.findViewById(R.id.tvNotifTitle);
            tvBody  = v.findViewById(R.id.tvNotifBody);
            tvTime  = v.findViewById(R.id.tvNotifTime);
        }
    }
}
