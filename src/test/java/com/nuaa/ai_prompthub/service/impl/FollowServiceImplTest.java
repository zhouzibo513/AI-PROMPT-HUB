package com.nuaa.ai_prompthub.service.impl;

import com.nuaa.ai_prompthub.entity.AppUser;
import com.nuaa.ai_prompthub.entity.Follow;
import com.nuaa.ai_prompthub.event.FollowEvent;
import com.nuaa.ai_prompthub.exception.BusinessException;
import com.nuaa.ai_prompthub.repository.AppUserRepository;
import com.nuaa.ai_prompthub.repository.FollowRepository;
import com.nuaa.ai_prompthub.vo.FollowVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

// 关注服务测试（含 Spring 事件机制观察者模式验证）
class FollowServiceImplTest {

    @Mock
    private FollowRepository followRepository;

    @Mock
    private AppUserRepository userRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private FollowServiceImpl followService;

    private AppUser follower;
    private AppUser author;
    private Follow follow;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        follower = new AppUser();
        follower.setId(1L);
        follower.setUsername("follower");
        follower.setNickname("粉丝用户");

        author = new AppUser();
        author.setId(2L);
        author.setUsername("author");
        author.setNickname("作者用户");
        author.setAvatar("https://example.com/avatar.jpg");

        follow = new Follow();
        follow.setId(1L);
        follow.setFollower(follower);
        follow.setAuthor(author);
    }

    // 关注成功，并验证 Spring 事件被发布
    @Test
    void testFollowAuthor_Success_PublishesEvent() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(follower));
        when(userRepository.findById(2L)).thenReturn(Optional.of(author));
        when(followRepository.existsByFollower_IdAndAuthor_Id(1L, 2L)).thenReturn(false);
        when(followRepository.save(any(Follow.class))).thenReturn(follow);

        FollowVO result = followService.followAuthor(1L, 2L);

        assertNotNull(result);
        assertEquals(2L, result.getAuthorId());
        assertEquals("author", result.getAuthorUsername());

        // 验证 Spring 关注事件被发布（观察者模式）
        verify(eventPublisher, times(1)).publishEvent(any(FollowEvent.class));
    }

    // 不能关注自己
    @Test
    void testFollowAuthor_Self() {
        assertThrows(BusinessException.class, () -> followService.followAuthor(1L, 1L));
        verify(eventPublisher, never()).publishEvent(any());
    }

    // 重复关注抛出异常，不发布事件
    @Test
    void testFollowAuthor_AlreadyFollowing() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(follower));
        when(userRepository.findById(2L)).thenReturn(Optional.of(author));
        when(followRepository.existsByFollower_IdAndAuthor_Id(1L, 2L)).thenReturn(true);

        assertThrows(BusinessException.class, () -> followService.followAuthor(1L, 2L));
        verify(eventPublisher, never()).publishEvent(any());
    }

    // 用户不存在时关注失败
    @Test
    void testFollowAuthor_UserNotFound() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(BusinessException.class, () -> followService.followAuthor(999L, 2L));
    }

    // 取消关注成功
    @Test
    void testUnfollowAuthor_Success() {
        when(followRepository.findByFollower_IdAndAuthor_Id(1L, 2L)).thenReturn(Optional.of(follow));

        followService.unfollowAuthor(1L, 2L);

        verify(followRepository, times(1)).delete(follow);
    }

    // 取消未关注的作者抛出异常
    @Test
    void testUnfollowAuthor_NotFollowing() {
        when(followRepository.findByFollower_IdAndAuthor_Id(1L, 2L)).thenReturn(Optional.empty());

        assertThrows(BusinessException.class, () -> followService.unfollowAuthor(1L, 2L));
    }

    // 查询关注列表
    @Test
    void testListFollowing_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(follower));
        when(followRepository.findByFollower_IdOrderByCreateTimeDesc(1L)).thenReturn(List.of(follow));

        List<FollowVO> result = followService.listFollowing(1L);

        assertEquals(1, result.size());
        assertEquals("author", result.get(0).getAuthorUsername());
    }

    // 查询粉丝列表
    @Test
    void testListFollowers_Success() {
        when(userRepository.findById(2L)).thenReturn(Optional.of(author));
        when(followRepository.findByAuthor_IdOrderByCreateTimeDesc(2L)).thenReturn(List.of(follow));

        List<FollowVO> result = followService.listFollowers(2L);

        assertEquals(1, result.size());
    }

    // 检查关注状态
    @Test
    void testIsFollowing() {
        when(followRepository.existsByFollower_IdAndAuthor_Id(1L, 2L)).thenReturn(true);

        assertTrue(followService.isFollowing(1L, 2L));
    }
}
