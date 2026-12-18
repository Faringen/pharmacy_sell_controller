package com.pharmacy.pharmacy_sell_app.util;

public class Resource<T> {
    public enum Status { LOADING, SUCCESS, ERROR }
    public final Status status;
    public final T data;
    public final String message;
    public final int code;

    private Resource(Status s, T d, String m, int c) { status = s; data = d; message = m; code = c; }

    public static <T> Resource<T> loading() { return new Resource<>(Status.LOADING, null, null, 0); }
    public static <T> Resource<T> success(T d) { return new Resource<>(Status.SUCCESS, d, null, 200); }
    public static <T> Resource<T> error(String m, int c) { return new Resource<>(Status.ERROR, null, m, c); }
}