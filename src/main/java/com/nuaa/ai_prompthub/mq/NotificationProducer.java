package com.nuaa.ai_prompthub.mq;

import com.nuaa.ai_prompthub.config.RabbitMQConfig;
import com.nuaa.ai_prompthub.entity.NotificationType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

// RabbitMQ 通知生产者：封装发送逻辑，供各 Service 调用
@Component
@Slf4j
public class NotificationProducer {

    private final RabbitTemplate rabbitTemplate;

    public NotificationProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    // 发送通知消息到 RabbitMQ
    public void send(NotificationMessage message) {
        log.info("[RabbitMQ] 发送通知消息: type={}, recipientUserId={}, title={}",
                message.getType(), message.getRecipientUserId(), message.getTitle());
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.NOTIFICATION_EXCHANGE,
                RabbitMQConfig.NOTIFICATION_ROUTING_KEY,
                message
        );
    }

    // 快捷发送：关注通知（枚举类型安全）
    public void sendFollowNotification(Long recipientUserId, String actorUsername) {
        send(new NotificationMessage(
                NotificationType.FOLLOW,
                recipientUserId,
                NotificationType.FOLLOW.getDefaultTitle(),
                "用户 " + actorUsername + " 关注了您",
                actorUsername,
                null
        ));
    }

    // 快捷发送：评论通知（枚举类型安全）
    public void sendCommentNotification(Long recipientUserId, String actorUsername, String promptTitle, Long promptId) {
        send(new NotificationMessage(
                NotificationType.COMMENT,
                recipientUserId,
                NotificationType.COMMENT.getDefaultTitle(),
                "用户 " + actorUsername + " 评论了您的 Prompt《" + promptTitle + "》",
                actorUsername,
                promptId
        ));
    }

    // 快捷发送：收藏通知（枚举类型安全）
    public void sendFavoriteNotification(Long recipientUserId, String actorUsername, String promptTitle, Long promptId) {
        send(new NotificationMessage(
                NotificationType.FAVORITE,
                recipientUserId,
                NotificationType.FAVORITE.getDefaultTitle(),
                "用户 " + actorUsername + " 收藏了您的 Prompt《" + promptTitle + "》",
                actorUsername,
                promptId
        ));
    }

    // 广播通知：向所有用户发送系统通知（管理员专用，枚举类型安全）
    public void sendBroadcast(String title, String content, List<Long> allUserIds) {
        log.info("[RabbitMQ] 广播通知: title={}, 用户数={}", title, allUserIds.size());
        for (Long userId : allUserIds) {
            send(new NotificationMessage(
                    NotificationType.SYSTEM,
                    userId,
                    title,
                    content,
                    null,
                    null
            ));
        }
        log.info("[RabbitMQ] 广播通知发送完成: title={}, 共 {} 条", title, allUserIds.size());
    }
}
