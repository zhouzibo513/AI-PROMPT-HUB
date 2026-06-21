package com.nuaa.ai_prompthub.service.impl;

import com.nuaa.ai_prompthub.entity.AppUser;
import com.nuaa.ai_prompthub.entity.Follow;
import com.nuaa.ai_prompthub.event.FollowEvent;
import com.nuaa.ai_prompthub.exception.BusinessException;
import com.nuaa.ai_prompthub.repository.AppUserRepository;
import com.nuaa.ai_prompthub.repository.FollowRepository;
import com.nuaa.ai_prompthub.service.FollowService;
import com.nuaa.ai_prompthub.vo.FollowVO;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

// 关注服务实现类
@Service
@Transactional
public class FollowServiceImpl implements FollowService {

    private final FollowRepository followRepository;
    private final AppUserRepository userRepository;
    private final ApplicationEventPublisher eventPublisher;

    public FollowServiceImpl(FollowRepository followRepository,
                             AppUserRepository userRepository,
                             ApplicationEventPublisher eventPublisher) {
        this.followRepository = followRepository;
        this.userRepository = userRepository;
        this.eventPublisher = eventPublisher;
    }

    // 关注作者
    @Override
    public FollowVO followAuthor(Long followerId, Long authorId) {
        if (followerId.equals(authorId)) {
            throw new BusinessException("不能关注自己");
        }

        AppUser follower = userRepository.findById(followerId)
            .orElseThrow(() -> new BusinessException("用户不存在"));

        AppUser author = userRepository.findById(authorId)
            .orElseThrow(() -> new BusinessException("作者不存在"));

        if (followRepository.existsByFollower_IdAndAuthor_Id(followerId, authorId)) {
            throw new BusinessException("已经关注过该作者");
        }

        Follow follow = new Follow();
        follow.setFollower(follower);
        follow.setAuthor(author);

        Follow saved = followRepository.save(follow);

        // 观察者模式：通过 Spring 事件机制发布关注事件，由 NotificationServiceImpl 监听处理
        eventPublisher.publishEvent(new FollowEvent(this, follower.getId(), follower.getUsername(), author.getId()));

        return convertToVO(saved);
    }

    // 取消关注
    @Override
    public void unfollowAuthor(Long followerId, Long authorId) {
        Follow follow = followRepository.findByFollower_IdAndAuthor_Id(followerId, authorId)
            .orElseThrow(() -> new BusinessException("未关注该作者"));

        followRepository.delete(follow);
    }

    // 查询我关注的作者列表
    @Override
    @Transactional(readOnly = true)
    public List<FollowVO> listFollowing(Long followerId) {
        userRepository.findById(followerId)
            .orElseThrow(() -> new BusinessException("用户不存在"));

        List<Follow> follows = followRepository.findByFollower_IdOrderByCreateTimeDesc(followerId);
        return follows.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    // 查询我的粉丝列表
    @Override
    @Transactional(readOnly = true)
    public List<FollowVO> listFollowers(Long authorId) {
        userRepository.findById(authorId)
            .orElseThrow(() -> new BusinessException("用户不存在"));

        // 粉丝查询：当前用户是被关注者（author），关注者是 follower
        List<Follow> follows = followRepository.findByAuthor_IdOrderByCreateTimeDesc(authorId);
        return follows.stream().map(f -> FollowVO.builder()
            .id(f.getId())
            .authorId(f.getFollower().getId())          // follower 才是粉丝
            .authorUsername(f.getFollower().getUsername())
            .authorNickname(f.getFollower().getNickname())
            .authorAvatar(f.getFollower().getAvatar())
            .createTime(f.getCreateTime())
            .build()
        ).collect(Collectors.toList());
    }

    // 检查是否已关注
    @Override
    @Transactional(readOnly = true)
    public boolean isFollowing(Long followerId, Long authorId) {
        return followRepository.existsByFollower_IdAndAuthor_Id(followerId, authorId);
    }

    // 将 Entity 转换为 VO（建造者模式）
    private FollowVO convertToVO(Follow follow) {
        return FollowVO.fromEntity(follow);
    }
}
