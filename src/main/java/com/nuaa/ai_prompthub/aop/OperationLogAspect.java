package com.nuaa.ai_prompthub.aop;

import com.nuaa.ai_prompthub.annotation.LogOperation;
import com.nuaa.ai_prompthub.entity.AppUser;
import com.nuaa.ai_prompthub.repository.OperationLogRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

// 操作日志 AOP 切面
// 自动记录标注了 @LogOperation 注解的方法执行信息
@Aspect
@Component
public class OperationLogAspect {

    private static final Logger log = LoggerFactory.getLogger(OperationLogAspect.class);

    private final OperationLogRepository operationLogRepository;

    public OperationLogAspect(OperationLogRepository operationLogRepository) {
        this.operationLogRepository = operationLogRepository;
    }

    // 环绕通知：拦截所有标注了 @LogOperation 的方法
    @Around("@annotation(com.nuaa.ai_prompthub.annotation.LogOperation)")
    public Object logOperation(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        
        // 获取方法签名和注解
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        LogOperation operationLogAnnotation = signature.getMethod().getAnnotation(LogOperation.class);
        
        // 获取请求信息
        HttpServletRequest request = null;
        try {
            RequestContextHolder.currentRequestAttributes();
            ServletRequestAttributes attributes = 
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                request = attributes.getRequest();
            }
        } catch (Exception e) {
            log.debug("无法获取HttpServletRequest: {}", e.getMessage());
        }

        // 获取当前用户
        AppUser currentUser = null;
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getPrincipal())) {
                Object principal = authentication.getPrincipal();
                // principal 是 JwtAuthenticationFilter 中存入的 AppUser 实体
                if (principal instanceof AppUser appUser) {
                    currentUser = appUser;
                }
            }
        } catch (Exception e) {
            log.debug("无法获取认证信息: {}", e.getMessage());
        }

        // 执行目标方法
        Object result = null;
        try {
            result = joinPoint.proceed();
            return result;
        } finally {
            // 计算耗时
            long executionTime = System.currentTimeMillis() - startTime;
            
            // 异步保存日志（避免影响主流程性能）
            try {
                saveLogAsync(joinPoint, operationLogAnnotation, request, currentUser, executionTime);
            } catch (Exception e) {
                log.error("保存操作日志失败: {}", e.getMessage(), e);
            }
        }
    }

    // 异步保存日志（实际项目中可以使用 @Async 或消息队列）
    private void saveLogAsync(ProceedingJoinPoint joinPoint,
                              LogOperation annotation,
                              HttpServletRequest request,
                              AppUser currentUser,
                              Long executionTime) {
        com.nuaa.ai_prompthub.entity.OperationLog logEntity = new com.nuaa.ai_prompthub.entity.OperationLog();

        // 设置操作描述
        logEntity.setOperation(annotation.value());

        // 设置方法名
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        logEntity.setMethodName(signature.getDeclaringTypeName() + "." + signature.getName());

        // 设置请求URI
        if (request != null) {
            logEntity.setRequestUri(request.getRequestURI());
            logEntity.setIpAddress(getClientIp(request));
        }

        // 直接从 SecurityContext 的 principal 获取用户，无需再查数据库
        logEntity.setUser(currentUser);
        // 冗余存储操作人名称，避免懒加载问题
        logEntity.setOperatorName(currentUser != null ? currentUser.getUsername() : "anonymous");

        // 设置执行耗时
        logEntity.setExecutionTime(executionTime);

        // 保存到数据库
        operationLogRepository.save(logEntity);

        // 同时输出到控制台日志
        log.info("操作日志 | {} | {} | 耗时: {}ms | 用户: {}",
            logEntity.getOperation(),
            logEntity.getMethodName(),
            executionTime,
            currentUser != null ? currentUser.getUsername() : "anonymous");
    }

    // 获取客户端真实IP
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 对于通过多个代理的情况，第一个IP为客户端真实IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
