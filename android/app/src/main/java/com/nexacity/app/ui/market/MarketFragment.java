package com.nexacity.app.ui.market;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.*;
import com.nexacity.app.R;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.model.*;
import com.nexacity.app.utils.SessionManager;
import retrofit2.*;
import java.util.List;
public class MarketFragment extends Fragment {
    private MarketProductAdapter adapter;
    @Override public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        return i.inflate(R.layout.fragment_market, c, false);
    }
    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        RecyclerView rv = v.findViewById(R.id.rvProducts);
        ProgressBar pb = v.findViewById(R.id.progressBar);
        EditText etSearch = v.findViewById(R.id.etSearch);
        if (rv != null) {
            rv.setLayoutManager(new GridLayoutManager(requireContext(), 2));
            adapter = new MarketProductAdapter(item -> {
                Toast.makeText(requireContext(), "Added: " + item.title, Toast.LENGTH_SHORT).show();
            });
            rv.setAdapter(adapter);
        }
        loadProducts(null, pb);
        if (etSearch != null) {
            etSearch.setOnEditorActionListener((tv, actionId, event) -> {
                loadProducts(tv.getText().toString(), pb);
                return true;
            });
        }
    }
    private void loadProducts(String q, ProgressBar pb) {
        if (pb != null) pb.setVisibility(View.VISIBLE);
        RetrofitClient.api().getProducts(null, q, null, null, 1).enqueue(new Callback<ApiResponse<PagedResult<ProductModel>>>() {
            @Override public void onResponse(Call<ApiResponse<PagedResult<ProductModel>>> c, Response<ApiResponse<PagedResult<ProductModel>>> r) {
                if (pb != null) pb.setVisibility(View.GONE);
                if (r.isSuccessful() && r.body() != null && r.body().data != null && adapter != null) {
                    List<ProductModel> items = r.body().data.items != null ? r.body().data.items : r.body().data.content;
                    if (items != null) adapter.setItems(items);
                }
            }
            @Override public void onFailure(Call<ApiResponse<PagedResult<ProductModel>>> c, Throwable t) {
                if (pb != null) pb.setVisibility(View.GONE);
            }
        });
    }
}