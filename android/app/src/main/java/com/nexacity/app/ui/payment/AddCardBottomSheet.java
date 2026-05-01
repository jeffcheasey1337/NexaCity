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

public class AddCardBottomSheet extends com.google.android.material.bottomsheet.BottomSheetDialogFragment {

    interface OnSave { void save(AddCardRequest req); }
    private final OnSave onSave;

    AddCardBottomSheet(OnSave onSave) { this.onSave = onSave; }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                               ViewGroup container, Bundle s) {
        View v = inflater.inflate(R.layout.bottom_sheet_add_card, container, false);

        android.widget.EditText etNumber  = v.findViewById(R.id.etCardNumber);
        android.widget.EditText etExpiry  = v.findViewById(R.id.etCardExpiry);
        android.widget.EditText etCvv     = v.findViewById(R.id.etCardCvv);
        android.widget.EditText etName    = v.findViewById(R.id.etCardName);
        android.widget.Button   btnSave   = v.findViewById(R.id.btnSaveCard);

        // Маска номера карты: XXXX XXXX XXXX XXXX
        etNumber.addTextChangedListener(new TextWatcher() {
            private boolean editing = false;
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {}
            @Override public void afterTextChanged(Editable s) {
                if (editing) return;
                editing = true;
                String digits = s.toString().replaceAll("[^\\d]", "");
                if (digits.length() > 16) digits = digits.substring(0, 16);
                StringBuilder formatted = new StringBuilder();
                for (int i = 0; i < digits.length(); i++) {
                    if (i > 0 && i % 4 == 0) formatted.append(' ');
                    formatted.append(digits.charAt(i));
                }
                s.replace(0, s.length(), formatted);
                editing = false;
            }
        });

        // Маска срока: MM/YY
        etExpiry.addTextChangedListener(new TextWatcher() {
            private boolean editing = false;
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {}
            @Override public void afterTextChanged(Editable s) {
                if (editing) return;
                editing = true;
                String digits = s.toString().replaceAll("[^\\d]", "");
                if (digits.length() > 4) digits = digits.substring(0, 4);
                if (digits.length() >= 3)
                    s.replace(0, s.length(), digits.substring(0,2) + "/" + digits.substring(2));
                else
                    s.replace(0, s.length(), digits);
                editing = false;
            }
        });

        btnSave.setOnClickListener(bv -> {
            String number = etNumber.getText().toString().replaceAll(" ", "");
            String expiry = etExpiry.getText().toString();
            String cvv    = etCvv.getText().toString();
            String name   = etName.getText().toString().trim();

            if (number.length() < 16) { etNumber.setError("Введи полный номер"); return; }
            if (expiry.length() < 5)  { etExpiry.setError("Введи срок MM/YY");  return; }
            if (cvv.length() < 3)     { etCvv.setError("Введи CVV");             return; }

            AddCardRequest req = new AddCardRequest();
            req.cardNumber = number; req.expiry = expiry;
            req.cvv = cvv; req.cardholderName = name;
            onSave.save(req);
            dismiss();
        });

        return v;
    }
}

// ════════════════════════════════════════════════════════
// CardAdapter
// ════════════════════════════════════════════════════════
