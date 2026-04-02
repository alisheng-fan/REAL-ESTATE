package com.realestate.common;

import lombok.Data;

@Data
public class GlobalResult<T> {
    private int code;
    private String message;
    private T data;

    public static <T> GlobalResult<T> success() {
        return success(null);
    }

    public static <T> GlobalResult<T> success(T data) {
        GlobalResult<T> result = new GlobalResult<>();
        result.setCode(200);
        result.setMessage("success");
        result.setData(data);
        return result;
    }

    public static <T> GlobalResult<T> error(int code, String message) {
        GlobalResult<T> result = new GlobalResult<>();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }

    public static <T> GlobalResult<T> error(String message) {
        return error(500, message);
    }
}