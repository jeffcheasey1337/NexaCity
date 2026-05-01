package com.nexacity.app.smarthome;
import android.os.Bundle;
import android.view.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.*;
import com.bumptech.glide.Glide;
import com.nexacity.app.R;
import com.nexacity.app.databinding.FragmentSmartHomeBinding;
import java.util.*;

public class DeviceAdapter extends ListAdapter<SmartDevice, DeviceAdapter.VH> {

    interface OnToggle { void toggle(SmartDevice d); }
    interface OnDetail { void open(SmartDevice d);   }
    private final OnToggle onToggle;
    private final OnDetail onDetail;
    private String roomFilter = null;

    DeviceAdapter(OnToggle t, OnDetail d) {
        super(new DiffUtil.ItemCallback<SmartDevice>() {
            @Override public boolean areItemsTheSame(@NonNull SmartDevice a, @NonNull SmartDevice b) {
                return a.id.equals(b.id);
            }
            @Override public boolean areContentsTheSame(@NonNull SmartDevice a, @NonNull SmartDevice b) {
                return a.isOn == b.isOn && a.isOnline == b.isOnline;
            }
        });
        this.onToggle = t; this.onDetail = d;
    }

    public void setRoomFilter(String room) {
        roomFilter = room;
        notifyDataSetChanged();
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext())
            .inflate(R.layout.item_smart_device, p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        SmartDevice dev = getItem(pos);

        // Фильтр по комнате
        if (roomFilter != null && !roomFilter.equalsIgnoreCase(dev.room)) {
            h.itemView.setVisibility(View.GONE); return;
        }
        h.itemView.setVisibility(View.VISIBLE);

        h.tvName.setText(dev.name);
        h.tvRoom.setText(dev.room != null ? dev.room : "");
        h.tvStatus.setText(dev.isOnline ? (dev.isOn ? "Включён" : "Выключен") : "Офлайн");
        h.tvStatus.setTextColor(h.itemView.getContext().getColor(
            dev.isOnline ? (dev.isOn ? R.color.nexaGreen : R.color.textSecondary)
                         : R.color.nexaRed));

        // Иконка по типу устройства
        h.ivIcon.setImageResource(deviceIcon(dev.type));
        h.ivIcon.setColorFilter(h.itemView.getContext().getColor(
            dev.isOn ? R.color.nexaBlue : R.color.textTertiary));

        // Фон карточки
        h.cardView.setCardBackgroundColor(h.itemView.getContext().getColor(
            dev.isOn ? R.color.nexaBlue : R.color.bgSecondary));

        h.switchDevice.setChecked(dev.isOn);
        h.switchDevice.setEnabled(dev.isOnline);
        h.switchDevice.setOnCheckedChangeListener((v, c) -> onToggle.toggle(dev));
        h.itemView.setOnLongClickListener(v -> { onDetail.open(dev); return true; });
    }

    private int deviceIcon(String type) {
        return switch (type != null ? type : "") {
            case "LIGHT"   -> R.drawable.ic_notification;
            case "THERMO"  -> R.drawable.ic_more;
            case "LOCK"    -> R.drawable.ic_face_id;
            case "SOCKET"  -> R.drawable.ic_add;
            case "CAMERA"  -> R.drawable.ic_add;
            case "CURTAIN" -> R.drawable.ic_close;
            case "TV"      -> R.drawable.ic_notification;
            default        -> R.drawable.ic_more;
        };
    }

    static class VH extends RecyclerView.ViewHolder {
        com.google.android.material.card.MaterialCardView cardView;
        android.widget.ImageView ivIcon;
        android.widget.TextView  tvName, tvRoom, tvStatus;
        com.google.android.material.switchmaterial.SwitchMaterial switchDevice;
        VH(View v) {
            super(v);
            cardView     = v.findViewById(R.id.cardDevice);
            ivIcon       = v.findViewById(R.id.ivDeviceIcon);
            tvName       = v.findViewById(R.id.tvDeviceName);
            tvRoom       = v.findViewById(R.id.tvDeviceRoom);
            tvStatus     = v.findViewById(R.id.tvDeviceStatus);
            switchDevice = v.findViewById(R.id.switchDevice);
        }
    }
}
