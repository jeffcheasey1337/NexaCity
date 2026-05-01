package com.nexacity.app.ui.market;
import android.os.Bundle;
import android.view.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import com.nexacity.app.R;
public class ProductDetailFragment extends Fragment {
    @Override public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        return i.inflate(R.layout.fragment_product_detail, c, false);
    }
}