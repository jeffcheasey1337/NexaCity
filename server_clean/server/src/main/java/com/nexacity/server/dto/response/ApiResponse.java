package com.nexacity.server.dto.response;

import lombok.Data;

@Data
public class ApiResponse<T> {
    public boolean success;
    public String  message;
    public T       data;

    public static <T> ApiResponse<T> ok(T data) {
        ApiResponse<T> r = new ApiResponse<>();
        r.success = true; r.data = data; return r;
    }

    public static <T> ApiResponse<T> error(String message) {
        ApiResponse<T> r = new ApiResponse<>();
        r.success = false; r.message = message; return r;
    }
}
