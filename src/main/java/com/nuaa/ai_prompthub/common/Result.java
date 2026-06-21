package com.nuaa.ai_prompthub.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

// 统一 API 响应体
// 所有接口返回此格式：{ code, message, data }
@Data
@Schema(description = "统一响应体")
public class Result<T> {

    @Schema(description = "状态码，200 表示成功", example = "200")
    private int code;

    @Schema(description = "提示信息", example = "操作成功")
    private String message;

    @Schema(description = "响应数据")
    private T data;

    // 成功响应（带 data）
    public static <T> Result<T> ok(T data) {
        Result<T> r = new Result<>();
        r.code = 200;
        r.message = "操作成功";
        r.data = data;
        return r;
    }

    // 成功响应（自定义 message）
    public static <T> Result<T> ok(String message, T data) {
        Result<T> r = new Result<>();
        r.code = 200;
        r.message = message;
        r.data = data;
        return r;
    }

    // 失败响应
    public static <T> Result<T> fail(int code, String message) {
        Result<T> r = new Result<>();
        r.code = code;
        r.message = message;
        return r;
    }

    // 400 参数错误
    public static <T> Result<T> badRequest(String message) {
        return fail(400, message);
    }

    // 401 认证失败
    public static <T> Result<T> unauthorized(String message) {
        return fail(401, message);
    }

    // 403 无权访问
    public static <T> Result<T> forbidden(String message) {
        return fail(403, message);
    }

    // 404 资源不存在
    public static <T> Result<T> notFound(String message) {
        return fail(404, message);
    }

    // 500 服务器错误
    public static <T> Result<T> error(String message) {
        return fail(500, message);
    }
}
