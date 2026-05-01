// ════════════════════════════════════════════════════════════
// Resource.java — Loading / Success / Error wrapper
// ════════════════════════════════════════════════════════════
package com.nexacity.app.utils;

public class Resource<T> {
    public enum Status { LOADING, SUCCESS, ERROR }

    public final Status status;
    public final T      data;
    public final String message;

    private Resource(Status s, T d, String m) { status = s; data = d; message = m; }

    public static <T> Resource<T> loading()            { return new Resource<>(Status.LOADING, null, null); }
    public static <T> Resource<T> success(T data)      { return new Resource<>(Status.SUCCESS, data, null); }
    public static <T> Resource<T> error(String msg)    { return new Resource<>(Status.ERROR, null, msg); }
    public static <T> Resource<T> error(String msg, T data) { return new Resource<>(Status.ERROR, data, msg); }

    public boolean isLoading() { return status == Status.LOADING; }
    public boolean isSuccess() { return status == Status.SUCCESS; }
    public boolean isError()   { return status == Status.ERROR; }
}

// ════════════════════════════════════════════════════════════
// SessionManager.java — EncryptedSharedPreferences
// ════════════════════════════════════════════════════════════