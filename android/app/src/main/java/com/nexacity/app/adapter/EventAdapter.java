package com.nexacity.app.adapter;
import android.view.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.*;
import com.bumptech.glide.Glide;
import com.nexacity.app.R;
import com.nexacity.app.model.*;
import java.util.List;

public class EventAdapter extends ListAdapter<EventModel, EventAdapter.VH> {

    public interface OnClick { void onClick(EventModel e); }
    private final OnClick onClick;

    public EventAdapter(OnClick onClick) {
        super(new DiffUtil.ItemCallback<EventModel>() {
            @Override public boolean areItemsTheSame(@NonNull EventModel a, @NonNull EventModel b) { return a.id == b.id; }
            @Override public boolean areContentsTheSame(@NonNull EventModel a, @NonNull EventModel b) { return a.soldTickets == b.soldTickets; }
        });
        this.onClick = onClick;
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_event, p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        EventModel e = getItem(pos);
        h.tvTitle.setText(e.title);
        h.tvType.setText(e.type);
        h.tvVenue.setText(e.venue);
        h.tvPrice.setText("от " + (int)e.minPrice + " ₽");

        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("d MMM, HH:mm",
            new java.util.Locale("ru"));
        h.tvDate.setText(sdf.format(new java.util.Date(e.eventDate)));

        int left = e.totalTickets - e.soldTickets;
        h.tvTickets.setText(left > 0 ? "Осталось: " + left : "Распродано");
        h.tvTickets.setTextColor(h.itemView.getContext().getColor(
            left > 0 ? R.color.nexaGreen : R.color.nexaRed));

        Glide.with(h.ivBanner).load(e.imageUrl).placeholder(R.drawable.ic_event_placeholder).into(h.ivBanner);
        h.itemView.setOnClickListener(v -> onClick.onClick(e));
    }

    static class VH extends RecyclerView.ViewHolder {
        android.widget.ImageView ivBanner;
        android.widget.TextView  tvTitle, tvType, tvVenue, tvDate, tvPrice, tvTickets;
        VH(View v) {
            super(v);
            ivBanner  = v.findViewById(R.id.ivEventBanner);
            tvTitle   = v.findViewById(R.id.tvEventTitle);
            tvType    = v.findViewById(R.id.tvEventType);
            tvVenue   = v.findViewById(R.id.tvVenue);
            tvDate    = v.findViewById(R.id.tvEventDate);
            tvPrice   = v.findViewById(R.id.tvEventPrice);
            tvTickets = v.findViewById(R.id.tvTicketsLeft);
        }
    }
}

// ════════════════════════════════════════════════════════
// CourseAdapter
// ════════════════════════════════════════════════════════
