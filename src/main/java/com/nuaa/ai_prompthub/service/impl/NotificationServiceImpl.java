package com.nuaa.ai_prompthub.service.impl;

import com.nuaa.ai_prompthub.entity.AppUser;
import com.nuaa.ai_prompthub.entity.Notification;
import com.nuaa.ai_prompthub.entity.NotificationType;
import com.nuaa.ai_prompthub.event.FollowEvent;
import com.nuaa.ai_prompthub.exception.BusinessException;
import com.nuaa.ai_prompthub.repository.AppUserRepository;
import com.nuaa.ai_prompthub.repository.NotificationRepository;
import com.nuaa.ai_prompthub.service.NotificationService;
import com.nuaa.ai_prompthub.vo.NotificationVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

// 通知服务实现（观察者模式 —— 观察者，监听 FollowEvent 等 Spring 事件）
@Service
@Slf4j
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final AppUserRepository userRepository;

    public NotificationServiceImpl(NotificationRepository notificationRepository,
                                   AppUserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    // 分页查询用户通知
    @Override
    @Transactional(readOnly = true)
    public Page<NotificationVO> listNotifications(Long userId, int page, int size) {
        userRepository.findById(userId)
            .orElseThrow(() -> new BusinessException("用户不存在"));

        PageRequest pageable = PageRequest.of(page, size);
        return notificationRepository.findByUser_IdOrderByCreateTimeDesc(userId, pageable)
            .map(this::convertToVO);
    }

    // 查询未读通知列表
    @Override
    @Transactional(readOnly = true)
    public List<NotificationVO> listUnreadNotifications(Long userId) {
        userRepository.findById(userId)
            .orElseThrow(() -> new BusinessException("用户不存在"));

        return notificationRepository.findByUser_IdAndIsReadFalseOrderByCreateTimeDesc(userId)
            .stream()
            .map(this::convertToVO)
            .collect(Collectors.toList());
    }

    // 统计未读通知数量
    @Override
    @Transactional(readOnly = true)
    public long countUnread(Long userId) {
        return notificationRepository.countByUser_IdAndIsReadFalse(userId);
    }

    // 标记单条通知为已读
    @Override
    @Transactional
    public void markAsRead(Long notificationId, Long userId) {
        Notification notification = notificationRepository.findById(notificationId)
            .orElseThrow(() -> new BusinessException("通知不存在"));

        if (!notification.getUser().getId().equals(userId)) {
            throw new BusinessException(403, "无权操作他人通知");
        }

        notification.setIsRead(true);
        notificationRepository.save(notification);
    }

    // 标记所有通知为已读
    @Override
    @Transactional
    public void markAllAsRead(Long userId) {
        List<Notification> unread = notificationRepository
            .findByUser_IdAndIsReadFalseOrderByCreateTimeDesc(userId);

        unread.forEach(n -> n.setIsRead(true));
        notificationRepository.saveAll(unread);
    }

    // 将实体转换为 VO（建造者模式）
    private NotificationVO convertToVO(Notification notification) {
        return NotificationVO.fromEntity(notification);
    }

    // ===== 观察者模式：监听 Spring 事件 =====

    // 监听关注事件，创建关注通知并持久化到数据库
    @EventListener
    @Transactional
    public void handleFollowEvent(FollowEvent event) {
        log.info("[观察者模式] 收到关注事件: follower={}, author={}",
                event.getFollowerUsername(), event.getAuthorId());

        AppUser recipient = userRepository.findById(event.getAuthorId()).orElse(null);
        if (recipient == null) {
            log.warn("被关注用户不存在: authorId={}, 跳过通知", event.getAuthorId());
            return;
        }

        // 不给自己发通知
        if (event.getFollowerId().equals(event.getAuthorId())) {
            return;
        }

        Notification notification = new Notification();
        notification.setUser(recipient);
        notification.setNotificationType(NotificationType.FOLLOW);
        notification.setTitle(NotificationType.FOLLOW.getDefaultTitle());
        notification.setContent("用户 " + event.getFollowerUsername() + " 关注了您");
        notification.setIsRead(false);

        notificationRepository.save(notification);
        log.info("关注通知已持久化: id={}, recipient={}", notification.getId(), recipient.getUsername());
    }
}
