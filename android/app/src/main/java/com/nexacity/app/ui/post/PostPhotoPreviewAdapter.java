package com.nexacity.app.ui.post;
import android.net.Uri;
import android.view.*;
import androidx.annotation.*;
import androidx.recyclerview.widget.*;
import com.nexacity.app.R;
import java.util.List;
public class PostPhotoPreviewAdapter extends RecyclerView.Adapter<PostPhotoPreviewAdapter.VH> {
    private final List<Uri> items;
    public PostPhotoPreviewAdapter(List<Uri> items) { this.items = items; }
    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_photo_preview, p, false));
    }
    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        h.iv.setImageURI(items.get(pos));
    }
    @Override public int getItemCount() { return items.size(); }
    static class VH extends RecyclerView.ViewHolder {
        android.widget.ImageView iv;
        VH(View v) { super(v); iv = v.findViewById(R.id.ivPhotoPreview); }
    }
}