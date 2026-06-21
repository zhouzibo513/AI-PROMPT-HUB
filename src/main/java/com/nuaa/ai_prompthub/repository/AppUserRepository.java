package com.nuaa.ai_prompthub.repository;

import com.nuaa.ai_prompthub.entity.AppUser;
import com.nuaa.ai_prompthub.repository.projection.LoginCredentialProjection;

import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

// 用户仓库（AppUserRepository）
// 责任：封装用户的基础查询与唯一性校验，供注册、登录、个人信息管理使用。
public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    // 根据用户名查询用户，找不到时返回 Optional.empty()
    Optional<AppUser> findByUsername(String username);

    // 根据邮箱查询用户，找不到时返回 Optional.empty()
    Optional<AppUser> findByEmail(String email);

    // 判断用户名是否已存在
    boolean existsByUsername(String username);

    // 判断邮箱是否已存在
    boolean existsByEmail(String email);

    // 根据用户名或邮箱查询用户，找不到时返回 Optional.empty()
    Optional<AppUser> findByUsernameOrEmail(String username, String email);

    // 登录时只查询必要字段，避免 select *
    @Query("select u.id as id, u.password as password, u.role as role from AppUser u where u.username = :username")
    Optional<LoginCredentialProjection> findLoginCredentialByUsername(@Param("username") String username);

    // 仅更新最后登录时间，避免重新加载用户整行数据
    @Modifying
    @Query("update AppUser u set u.lastLoginTime = :lastLoginTime where u.id = :userId")
    void updateLastLoginTime(@Param("userId") Long userId, @Param("lastLoginTime") LocalDateTime lastLoginTime);

    // 管理员搜索用户：用户名/昵称/邮箱模糊匹配
    @Query("SELECT u FROM AppUser u WHERE u.username LIKE :kw OR u.nickname LIKE :kw OR u.email LIKE :kw")
    Page<AppUser> searchByKeyword(@Param("kw") String keyword, Pageable pageable);
}

