package com.nexacity.app.offline;
import android.animation.*;
import android.content.Context;
import android.view.*;
import android.widget.TextView;
import androidx.lifecycle.*;
import com.nexacity.app.R;

public class DatabasePatch {
    // В NexaCityDatabase.java:
    // @Database(entities = {..., PendingActionEntity.class}, version = 2)
    // public abstract PendingActionDao pendingActionDao();
}
