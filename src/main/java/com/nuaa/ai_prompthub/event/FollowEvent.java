package com.nuaa.ai_prompthub.event;

import org.springframework.context.ApplicationEvent;

// 关注事件（观察者模式 —— 事件对象）
// 责任：封装关注行为产生的事件，由被观察者（FollowServiceImpl）发布，由观察者（NotificationServiceImpl）监听。
public class FollowEvent extends ApplicationEvent {

    private final Long followerId;
    private final String followerUsername;
    private final Long authorId;

    public FollowEvent(Object source, Long followerId, String followerUsername, Long authorId) {
        super(source);
        this.followerId = followerId;
        this.followerUsername = followerUsername;
        this.authorId = authorId;
    }

    public Long getFollowerId() {
        return followerId;
    }

    public String getFollowerUsername() {
        return followerUsername;
    }

    public Long getAuthorId() {
        return authorId;
    }
}
