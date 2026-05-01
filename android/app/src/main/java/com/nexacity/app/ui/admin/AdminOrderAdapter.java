package com.nexacity.app.ui.admin;
import android.view.*;
import androidx.annotation.*;
import androidx.recyclerview.widget.*;
import com.nexacity.app.R;
import com.nexacity.app.model.OrderModel;
public class AdminOrderAdapter extends ListAdapter<OrderModel, AdminOrderAdapter.VH> {
    interface OnAction { void action(OrderModel o); }
    private final OnAction onAction;
    public AdminOrderAdapter(OnAction a) {
        super(new DiffUtil.ItemCallback<OrderModel>() {
            @Override public boolean areItemsTheSame(@NonNull OrderModel a, @NonNull OrderModel b) { return a.id == b.id; }
            @Override public boolean areContentsTheSame(@NonNull OrderModel a, @NonNull OrderModel b) { return a.status != null && a.status.equals(b.status); }
        });
        this.onAction = a;
    }
    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_admin_order, p, false));
    }
    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        OrderModel o = getItem(pos);
        h.tvId.setText("#" + o.id);
        h.tvStatus.setText(o.status != null ? o.status : "");
        h.tvTotal.setText(String.valueOf((int)o.total) + " руб.");
        h.btnApprove.setOnClickListener(v -> onAction.action(o));
        h.btnReject.setOnClickListener(v -> onAction.action(o));
    }
    @Override public int getItemCount() { return getCurrentList().size(); }
    static class VH extends RecyclerView.ViewHolder {
        android.widget.TextView tvId, tvStatus, tvTotal;
        android.widget.Button btnApprove, btnReject;
        VH(View v) { super(v);
            tvId = v.findViewById(R.id.tvOrderId);
            tvStatus = v.findViewById(R.id.tvOrderStatus);
            tvTotal = v.findViewById(R.id.tvOrderTotal);
            btnApprove = v.findViewById(R.id.btnApprove);
            btnReject = v.findViewById(R.id.btnReject);
        }
    }
}