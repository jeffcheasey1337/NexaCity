package com.nexacity.app.ui.address;
import android.os.Bundle;
import android.view.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.*;
import com.google.android.gms.common.api.Status;
import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.widget.*;
import com.google.android.libraries.places.widget.listener.PlaceSelectionListener;
import com.nexacity.app.R;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.model.*;
import retrofit2.*;
import java.util.Arrays;
import java.util.List;

public class AddressAdapter extends ListAdapter<AddressModel, AddressAdapter.VH> {

    interface Action { void run(AddressModel a); }
    private final Action onDefault, onDelete, onEdit;

    AddressAdapter(Action d, Action del, Action edit) {
        super(new DiffUtil.ItemCallback<AddressModel>() {
            @Override public boolean areItemsTheSame(@NonNull AddressModel a, @NonNull AddressModel b) { return a.id == b.id; }
            @Override public boolean areContentsTheSame(@NonNull AddressModel a, @NonNull AddressModel b) { return a.isDefault == b.isDefault; }
        });
        onDefault = d; onDelete = del; onEdit = edit;
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext())
            .inflate(R.layout.item_address, p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        AddressModel addr = getItem(pos);
        h.tvLabel.setText(addr.label);
        h.tvAddress.setText(addr.street + (addr.building != null ? ", " + addr.building : "")
            + (addr.apartment != null ? ", кв. " + addr.apartment : ""));
        h.ivDefault.setVisibility(addr.isDefault ? View.VISIBLE : View.GONE);
        h.btnDefault.setVisibility(addr.isDefault ? View.GONE : View.VISIBLE);
        h.btnDefault.setOnClickListener(v -> onDefault.run(addr));
        h.btnDelete.setOnClickListener(v -> onDelete.run(addr));
        h.itemView.setOnClickListener(v -> onEdit.run(addr));
    }

    static class VH extends RecyclerView.ViewHolder {
        android.widget.TextView  tvLabel, tvAddress;
        android.widget.ImageView ivDefault;
        android.widget.Button    btnDefault, btnDelete;
        VH(View v) {
            super(v);
            tvLabel   = v.findViewById(R.id.tvAddressLabel);
            tvAddress = v.findViewById(R.id.tvAddressText);
            ivDefault = v.findViewById(R.id.ivAddressDefault);
            btnDefault= v.findViewById(R.id.btnAddressSetDefault);
            btnDelete = v.findViewById(R.id.btnAddressDelete);
        }
    }
}
