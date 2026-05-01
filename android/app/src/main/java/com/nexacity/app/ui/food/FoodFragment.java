package com.nexacity.app.ui.food;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.*;
import com.nexacity.app.R;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.model.*;
import retrofit2.*;
import java.util.List;
public class FoodFragment extends Fragment {
    private FoodRestaurantAdapter adapter;
    @Override public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        return i.inflate(R.layout.fragment_food, c, false);
    }
    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        RecyclerView rv = v.findViewById(R.id.rvRestaurants);
        ProgressBar pb = v.findViewById(R.id.progressBar);
        if (rv != null) {
            rv.setLayoutManager(new LinearLayoutManager(requireContext()));
            adapter = new FoodRestaurantAdapter(rest -> {
                Toast.makeText(requireContext(), rest.name, Toast.LENGTH_SHORT).show();
            });
            rv.setAdapter(adapter);
        }
        if (pb != null) pb.setVisibility(View.VISIBLE);
        RetrofitClient.api().getRestaurants(null, null, null).enqueue(new Callback<ApiResponse<List<RestaurantModel>>>() {
            @Override public void onResponse(Call<ApiResponse<List<RestaurantModel>>> c, Response<ApiResponse<List<RestaurantModel>>> r) {
                if (pb != null) pb.setVisibility(View.GONE);
                if (r.isSuccessful() && r.body() != null && r.body().data != null && adapter != null)
                    adapter.setItems(r.body().data);
            }
            @Override public void onFailure(Call<ApiResponse<List<RestaurantModel>>> c, Throwable t) {
                if (pb != null) pb.setVisibility(View.GONE);
            }
        });
    }
}