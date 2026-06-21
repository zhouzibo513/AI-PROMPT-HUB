package com.nuaa.ai_prompthub.command;

import com.nuaa.ai_prompthub.entity.AppUser;
import com.nuaa.ai_prompthub.mq.NotificationProducer;
import com.nuaa.ai_prompthub.repository.AppUserRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// 广播通知命令（Command 模式的具体命令）
// 将"向所有用户广播通知"这一管理员操作封装为命令对象。
// Receiver：NotificationProducer + AppUserRepository
public class BroadcastNotificationCommand implements AdminCommand<Map<String, Object>> {
    private final NotificationProducer notificationProducer;
    private final AppUserRepository userRepository;
    private final String title;
    private final String content;

    public BroadcastNotificationCommand(NotificationProducer notificationProducer,
                                        AppUserRepository userRepository,
                                        String title,
                                        String content) {
        this.notificationProducer = notificationProducer;
        this.userRepository = userRepository;
        this.title = title;
        this.content = content;
    }

    @Override
    public Map<String, Object> execute() {
        List<Long> allUserIds = userRepository.findAll().stream()
                .map(AppUser::getId)
                .toList();

        notificationProducer.sendBroadcast(title, content, allUserIds);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("title", title);
        result.put("totalRecipients", allUserIds.size());
        return result;
    }

    @Override
    public String getCommandName() {
        return "BroadcastNotification";
    }

    @Override
    public String describe() {
        return String.format("广播通知「%s」", title);
    }
}
