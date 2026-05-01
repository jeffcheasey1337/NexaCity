package com.nexacity.app.model;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ApiResponse<T> {
    public boolean success;
    public String  message;
    public T       data;
}
