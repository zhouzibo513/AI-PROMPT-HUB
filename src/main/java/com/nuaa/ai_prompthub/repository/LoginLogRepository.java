package com.nuaa.ai_prompthub.repository;

import com.nuaa.ai_prompthub.entity.LoginLog;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

// 登录日志仓库（LoginLogRepository）
// 责任：封装登录日志查询、分页与状态统计，供安全审计和异常登录检测使用。
public interface LoginLogRepository extends JpaRepository<LoginLog, Long> {

    // 分页查询某个用户名的登录日志，按登录时间从新到旧排列
    Page<LoginLog> findByUsernameOrderByLoginTimeDesc(String username, Pageable pageable);

    // 分页查询某个用户的登录日志，按登录时间从新到旧排列
    Page<LoginLog> findByUser_IdOrderByLoginTimeDesc(Long userId, Pageable pageable);

    // 查询某个用户最近的 50 条登录日志
    List<LoginLog> findTop50ByUser_IdOrderByLoginTimeDesc(Long userId);

    // 查询最近的 50 条登录日志
    List<LoginLog> findTop50ByOrderByLoginTimeDesc();

    // 查询某种登录状态的登录日志，按登录时间从新到旧排列
    List<LoginLog> findByLoginStatusOrderByLoginTimeDesc(String loginStatus);
}

