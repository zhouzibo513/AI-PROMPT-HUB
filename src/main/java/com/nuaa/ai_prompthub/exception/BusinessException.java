package com.nuaa.ai_prompthub.exception;

//import lombok.Data;
import lombok.Getter;

// 业务异常类
// 责任：封装业务逻辑中的错误，由全局异常处理器统一转换为 Result 格式返回
@Getter
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(String message) {
        super(message);
        this.code = 400; // 默认 400 错误
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}
