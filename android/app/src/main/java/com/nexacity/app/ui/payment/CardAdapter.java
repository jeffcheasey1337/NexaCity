package com.nexacity.app.ui.payment;
import android.os.Bundle;
import android.text.*;
import android.view.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.*;
import com.nexacity.app.R;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.model.*;
import retrofit2.*;
import java.util.List;

public class CardAdapter extends ListAdapter<PaymentCardModel, CardAdapter.VH> {

    interface OnDefault { void set(PaymentCardModel c); }
    interface OnDelete  { void delete(PaymentCardModel c); }
    private final OnDefault onDefault;
    private final OnDelete  onDelete;

    CardAdapter(OnDefault d, OnDelete del) {
        super(new DiffUtil.ItemCallback<PaymentCardModel>() {
            @Override public boolean areItemsTheSame(@NonNull PaymentCardModel a, @NonNull PaymentCardModel b) { return a.id == b.id; }
            @Override public boolean areContentsTheSame(@NonNull PaymentCardModel a, @NonNull PaymentCardModel b) { return a.isDefault == b.isDefault; }
        });
        onDefault = d; onDelete = del;
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext())
            .inflate(R.layout.item_payment_card, p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        PaymentCardModel card = getItem(pos);
        h.tvNumber.setText("•••• •••• •••• " + card.lastFour);
        h.tvExpiry.setText(card.expiry);
        h.tvType.setText(card.brand); // VISA / MASTERCARD
        h.ivDefault.setVisibility(card.isDefault ? View.VISIBLE : View.INVISIBLE);
        h.btnSetDefault.setVisibility(card.isDefault ? View.GONE : View.VISIBLE);
        h.btnSetDefault.setOnClickListener(v -> onDefault.set(card));
        h.btnDelete.setOnClickListener(v -> onDelete.delete(card));

        // Цвет карточки по типу
        int bg = "VISA".equals(card.brand) ? R.color.nexaBlue : R.color.nexaPurple;
        h.cardView.setCardBackgroundColor(
            h.itemView.getContext().getColor(bg));
    }

    static class VH extends RecyclerView.ViewHolder {
        com.google.android.material.card.MaterialCardView cardView;
        android.widget.TextView  tvNumber, tvExpiry, tvType;
        android.widget.ImageView ivDefault;
        android.widget.Button    btnSetDefault, btnDelete;
        VH(View v) {
            super(v);
            cardView     = v.findViewById(R.id.cardPayment);
            tvNumber     = v.findViewById(R.id.tvCardNumber);
            tvExpiry     = v.findViewById(R.id.tvCardExpiry);
            tvType       = v.findViewById(R.id.tvCardType);
            ivDefault    = v.findViewById(R.id.ivCardDefault);
            btnSetDefault= v.findViewById(R.id.btnSetDefault);
            btnDelete    = v.findViewById(R.id.btnDeleteCard);
        }
    }
}
