package com.nexacity.app.model;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class CategoryModel {
    public long   id, parentId;
    public String name, iconUrl, colorHex, module;
    public int    sortOrder;
}

// ── Order ───────────────────────────────────────────────────
