package com.nuaa.ai_prompthub.service.impl;

import com.nuaa.ai_prompthub.entity.AppUser;
import com.nuaa.ai_prompthub.entity.Notification;
import com.nuaa.ai_prompthub.entity.NotificationType;
import com.nuaa.ai_prompthub.exception.BusinessException;
import com.nuaa.ai_prompthub.repository.AppUserRepository;
import com.nuaa.ai_prompthub.repository.NotificationRepository;
import com.nuaa.ai_prompthub.vo.NotificationVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

// 通知服务测试（查询、已读管理验证）
class NotificationServiceImplTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private AppUserRepository userRepository;

    @InjectMocks
    private NotificationServiceImpl notificationService;

    private AppUser testUser;
    private Notification testNotification;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        testUser = new AppUser();
        testUser.setId(1L);
        testUser.setUsername("author");

        testNotification = new Notification();
        testNotification.setId(1L);
        testNotification.setUser(testUser);
        testNotification.setNotificationType(NotificationType.FOLLOW);
        testNotification.setTitle("新粉丝关注");
        testNotification.setContent("用户 follower 关注了您");
        testNotification.setIsRead(false);
    }

    // 分页查询通知
    @Test
    void testListNotifications_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        List<Notification> notifications = List.of(testNotification);
        Page<Notification> page = new PageImpl<>(notifications, PageRequest.of(0, 10), 1);
        when(notificationRepository.findByUser_IdOrderByCreateTimeDesc(eq(1L), any())).thenReturn(page);

        Page<NotificationVO> result = notificationService.listNotifications(1L, 0, 10);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("FOLLOW", result.getContent().get(0).getNotificationType());
    }

    // 查询未读通知
    @Test
    void testListUnreadNotifications_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(notificationRepository.findByUser_IdAndIsReadFalseOrderByCreateTimeDesc(1L))
            .thenReturn(List.of(testNotification));

        List<NotificationVO> result = notificationService.listUnreadNotifications(1L);

        assertEquals(1, result.size());
        assertFalse(result.get(0).getIsRead());
    }

    // 统计未读数量
    @Test
    void testCountUnread() {
        when(notificationRepository.countByUser_IdAndIsReadFalse(1L)).thenReturn(5L);

        long count = notificationService.countUnread(1L);

        assertEquals(5L, count);
    }

    // 标记已读成功
    @Test
    void testMarkAsRead_Success() {
        when(notificationRepository.findById(1L)).thenReturn(Optional.of(testNotification));
        when(notificationRepository.save(any())).thenReturn(testNotification);

        notificationService.markAsRead(1L, 1L);

        assertTrue(testNotification.getIsRead());
        verify(notificationRepository, times(1)).save(testNotification);
    }

    // 无权标记他人通知为已读
    @Test
    void testMarkAsRead_NoPermission() {
        when(notificationRepository.findById(1L)).thenReturn(Optional.of(testNotification));

        assertThrows(BusinessException.class, () -> notificationService.markAsRead(1L, 999L));
    }

    // 通知不存在时抛出异常
    @Test
    void testMarkAsRead_NotFound() {
        when(notificationRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(BusinessException.class, () -> notificationService.markAsRead(999L, 1L));
    }

    // 全部标记已读
    @Test
    void testMarkAllAsRead() {
        Notification n2 = new Notification();
        n2.setId(2L);
        n2.setUser(testUser);
        n2.setIsRead(false);

        when(notificationRepository.findByUser_IdAndIsReadFalseOrderByCreateTimeDesc(1L))
            .thenReturn(List.of(testNotification, n2));

        notificationService.markAllAsRead(1L);

        verify(notificationRepository, times(1)).saveAll(any());
    }
}
