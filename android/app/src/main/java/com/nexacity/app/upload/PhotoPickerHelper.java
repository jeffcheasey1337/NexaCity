package com.nexacity.app.upload;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.fragment.app.Fragment;
import java.util.ArrayList;
import java.util.List;
public class PhotoPickerHelper {
    public interface OnPicked { void onPicked(List<Uri> uris); }
    private final ActivityResultLauncher<String> launcher;
    private OnPicked callback;
    public PhotoPickerHelper(Fragment fragment) {
        launcher = fragment.registerForActivityResult(
            new ActivityResultContracts.GetMultipleContents(),
            uris -> { if (callback != null && uris != null) callback.onPicked(new ArrayList<>(uris)); });
    }
    public void pick(OnPicked cb) { this.callback = cb; launcher.launch("image/*"); }
}