package com.nexacity.app.ui.reviews;
import android.os.Bundle;
import android.view.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.*;
import com.nexacity.app.R;
public class ReviewsListFragment extends Fragment {
    @Override public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        return i.inflate(R.layout.fragment_reviews_list, c, false);
    }
    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        RecyclerView rv = v.findViewById(R.id.rvReviews);
        if (rv != null) rv.setLayoutManager(new LinearLayoutManager(requireContext()));
    }
}