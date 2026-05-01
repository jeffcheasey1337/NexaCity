package com.nexacity.app.ui.admin;
import android.view.*;
import android.widget.*;
import androidx.annotation.*;
import androidx.recyclerview.widget.*;
import com.nexacity.app.R;
import com.nexacity.app.model.UserModel;
import java.util.*;
public class AdminUserAdapter extends RecyclerView.Adapter<AdminUserAdapter.VH> {
    public interface OnBan { void onBan(UserModel u); }
    private List<UserModel> items = new ArrayList<>();
    private final OnBan listener;
    public AdminUserAdapter(OnBan l) { this.listener = l; }
    public void setItems(List<UserModel> list) { items = list; notifyDataSetChanged(); }
    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_admin_user, p, false));
    }
    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        UserModel u = items.get(pos);
        if (h.tvName != null) h.tvName.setText(u.name != null ? u.name : "");
        if (h.tvEmail != null) h.tvEmail.setText(u.email != null ? u.email : "");
        boolean banned = u.banned || u.isBanned;
        if (h.btnBan != null) {
            h.btnBan.setText(banned ? "Unban" : "Ban");
            h.btnBan.setOnClickListener(v -> listener.onBan(u));
        }
    }
    @Override public int getItemCount() { return items.size(); }
    static class VH extends RecyclerView.ViewHolder {
        TextView tvName, tvEmail; Button btnBan;
        VH(View v) { super(v);
            tvName = v.findViewById(R.id.tvAdminUserName);
            tvEmail = v.findViewById(R.id.tvAdminUserEmail);
            btnBan = v.findViewById(R.id.btnBanUser);
        }
    }
}