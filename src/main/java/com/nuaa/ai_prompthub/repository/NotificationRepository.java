package com.nuaa.ai_prompthub.repository;

import com.nuaa.ai_prompthub.entity.Notification;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

// 通知仓库（NotificationRepository）
// 责任：封装用户通知的分页、未读统计和类型查询，供通知中心使用。
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    // 分页查询某个用户的通知，按创建时间从新到旧排列
    Page<Notification> findByUser_IdOrderByCreateTimeDesc(Long userId, Pageable pageable);

    // 查询某个用户未读通知列表，按创建时间从新到旧排列
    List<Notification> findByUser_IdAndIsReadFalseOrderByCreateTimeDesc(Long userId);

    // 统计某个用户未读通知数量
    long countByUser_IdAndIsReadFalse(Long userId);

    // 按通知类型查询某个用户的通知列表
    List<Notification> findByUser_IdAndNotificationTypeOrderByCreateTimeDesc(Long userId, String notificationType);
}

