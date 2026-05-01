package com.nexacity.app.ui.home;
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
public class HomeFragment extends Fragment {
    @Override public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        return i.inflate(R.layout.fragment_home, c, false);
    }
    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        // Приветствие
        TextView tvWelcome = v.findViewById(R.id.tvWelcome);
        String name = SessionManager.get(requireContext()).getUserName();
        if (tvWelcome != null) tvWelcome.setText("Hello, " + (name != null ? name : "User") + "!");
        // Загрузить продукты
        RecyclerView rvProducts = v.findViewById(R.id.rvHomeProducts);
        if (rvProducts != null) {
            rvProducts.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
            RetrofitClient.api().getProducts(null, null, null, null, 1).enqueue(new Callback<ApiResponse<PagedResult<ProductModel>>>() {
                @Override public void onResponse(Call<ApiResponse<PagedResult<ProductModel>>> c2, Response<ApiResponse<PagedResult<ProductModel>>> r) {
                    if (r.isSuccessful() && r.body() != null && r.body().data != null) {
                        HomeProductAdapter adapter = new HomeProductAdapter(r.body().data.items != null ? r.body().data.items : r.body().data.content);
                        rvProducts.setAdapter(adapter);
                    }
                }
                @Override public void onFailure(Call<ApiResponse<PagedResult<ProductModel>>> c2, Throwable t) {}
            });
        }
        // Загрузить рестораны
        RecyclerView rvRest = v.findViewById(R.id.rvHomeRestaurants);
        if (rvRest != null) {
            rvRest.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
            RetrofitClient.api().getRestaurants(null, null, null).enqueue(new Callback<ApiResponse<List<RestaurantModel>>>() {
                @Override public void onResponse(Call<ApiResponse<List<RestaurantModel>>> c2, Response<ApiResponse<List<RestaurantModel>>> r) {
                    if (r.isSuccessful() && r.body() != null && r.body().data != null) {
                        HomeRestaurantAdapter adapter = new HomeRestaurantAdapter(r.body().data);
                        rvRest.setAdapter(adapter);
                    }
                }
                @Override public void onFailure(Call<ApiResponse<List<RestaurantModel>>> c2, Throwable t) {}
            });
        }
    }
}