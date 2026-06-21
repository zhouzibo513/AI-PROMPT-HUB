package com.nuaa.ai_prompthub.exception;

import com.nuaa.ai_prompthub.common.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// 全局异常处理器
// 责任：捕获所有 Controller 层抛出的异常，统一转换为 Result 格式返回，让 Swagger UI 能正确展示错误信息。
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // 参数校验失败（@Valid 校验不通过）
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Result<Void>> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
            .map(e -> e.getField() + ": " + e.getDefaultMessage())
            .reduce((a, b) -> a + "; " + b)
            .orElse("参数校验失败");
        return ResponseEntity.badRequest().body(Result.badRequest(message));
    }

    // 业务异常（自定义异常）
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Result<Void>> handleBusiness(BusinessException ex) {
        log.debug("业务异常: {}", ex.getMessage());
        return ResponseEntity.badRequest().body(Result.fail(ex.getCode(), ex.getMessage()));
    }

    // 非法参数（业务逻辑中的参数校验、登录失败等）
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Result<Void>> handleIllegalArgument(IllegalArgumentException ex) {
        log.debug("业务异常: {}", ex.getMessage());
        return ResponseEntity.badRequest().body(Result.badRequest(ex.getMessage()));
    }

    // 非法状态（用户名已存在、邮箱已占用等）
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Result<Void>> handleIllegalState(IllegalStateException ex) {
        log.debug("状态异常: {}", ex.getMessage());
        return ResponseEntity.badRequest().body(Result.badRequest(ex.getMessage()));
    }

    // 兜底处理
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Void>> handleException(Exception ex) {
        log.error("未捕获异常", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(Result.error("服务器内部错误"));
    }
}
