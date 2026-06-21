package com.nuaa.ai_prompthub.service;

import com.nuaa.ai_prompthub.vo.NotificationVO;
import org.springframework.data.domain.Page;

// 通知服务接口（观察者模式 —— 观察者）
// 责任：管理用户通知的创建、查询和标记已读操作。
public interface NotificationService {

    // 分页查询用户通知
    Page<NotificationVO> listNotifications(Long userId, int page, int size);

    // 查询未读通知列表
    java.util.List<NotificationVO> listUnreadNotifications(Long userId);

    // 统计未读通知数量
    long countUnread(Long userId);

    // 标记单条通知为已读
    void markAsRead(Long notificationId, Long userId);

    // 标记所有通知为已读
    void markAllAsRead(Long userId);
}
