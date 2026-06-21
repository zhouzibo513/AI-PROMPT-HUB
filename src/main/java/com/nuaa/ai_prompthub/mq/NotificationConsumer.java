package com.nuaa.ai_prompthub.mq;

import com.nuaa.ai_prompthub.config.RabbitMQConfig;
import com.nuaa.ai_prompthub.entity.AppUser;
import com.nuaa.ai_prompthub.entity.Notification;
import com.nuaa.ai_prompthub.repository.AppUserRepository;
import com.nuaa.ai_prompthub.repository.NotificationRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

// RabbitMQ 通知消费者：监听队列并将通知持久化到数据库
@Component
@Slf4j
public class NotificationConsumer {

    private final NotificationRepository notificationRepository;
    private final AppUserRepository userRepository;

    public NotificationConsumer(NotificationRepository notificationRepository,
                                AppUserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    // 监听通知队列，自动接收并保存通知
    @RabbitListener(queues = RabbitMQConfig.NOTIFICATION_QUEUE)
    @Transactional
    public void handleNotification(NotificationMessage message) {
        log.info("[RabbitMQ] 收到通知消息: type={}, recipientUserId={}, title={}",
                message.getType(), message.getRecipientUserId(), message.getTitle());

        AppUser recipient = userRepository.findById(message.getRecipientUserId()).orElse(null);
        if (recipient == null) {
            log.warn("接收通知的用户不存在: userId={}, 跳过保存", message.getRecipientUserId());
            return;
        }

        // 不给自己发通知（如作者评论自己的 Prompt）
        if (message.getActorUsername() != null &&
                message.getActorUsername().equals(recipient.getUsername())) {
            log.info("跳过自我通知: actor={}", message.getActorUsername());
            return;
        }

        Notification notification = new Notification();
        notification.setUser(recipient);
        notification.setNotificationType(message.getType());
        notification.setTitle(message.getTitle());
        notification.setContent(message.getContent());
        notification.setIsRead(false);

        notificationRepository.save(notification);
        log.info("通知已持久化: id={}, type={}, recipient={}",
                notification.getId(), message.getType(), recipient.getUsername());
    }
}
