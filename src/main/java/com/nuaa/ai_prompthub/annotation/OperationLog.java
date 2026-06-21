package com.nuaa.ai_prompthub.annotation;

import java.lang.annotation.*;

// 操作日志注解
// 用于标记需要记录操作日志的方法
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OperationLog {

    // 操作描述，例如 "创建 Prompt"、"删除评论"
    String value() default "";

    // 操作类型（可选）
    String type() default "";
}
