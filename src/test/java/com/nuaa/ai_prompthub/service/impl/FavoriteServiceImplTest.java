package com.nuaa.ai_prompthub.service.impl;

import com.nuaa.ai_prompthub.entity.AppUser;
import com.nuaa.ai_prompthub.entity.Favorite;
import com.nuaa.ai_prompthub.entity.Prompt;
import com.nuaa.ai_prompthub.exception.BusinessException;
import com.nuaa.ai_prompthub.mq.NotificationProducer;
import com.nuaa.ai_prompthub.repository.AppUserRepository;
import com.nuaa.ai_prompthub.repository.FavoriteRepository;
import com.nuaa.ai_prompthub.repository.PromptRepository;
import com.nuaa.ai_prompthub.vo.FavoriteVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

// 收藏服务实现类测试
class FavoriteServiceImplTest {

    @Mock
    private FavoriteRepository favoriteRepository;

    @Mock
    private AppUserRepository userRepository;

    @Mock
    private PromptRepository promptRepository;

    @Mock
    private NotificationProducer notificationProducer;

    @InjectMocks
    private FavoriteServiceImpl favoriteService;

    private AppUser testUser;
    private Prompt testPrompt;
    private Favorite testFavorite;

    // 初始化测试数据
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // 创建测试用户
        testUser = new AppUser();
        testUser.setId(1L);
        testUser.setUsername("testuser");

        // 创建测试 Prompt
        testPrompt = new Prompt();
        testPrompt.setId(1L);
        testPrompt.setTitle("测试 Prompt");
        testPrompt.setSummary("测试摘要");
        testPrompt.setPromptType("CUSTOM");
        testPrompt.setAuthor(testUser);
        testPrompt.setFavoriteCount(0);

        // 创建测试收藏
        testFavorite = new Favorite();
        testFavorite.setId(1L);
        testFavorite.setUser(testUser);
        testFavorite.setPrompt(testPrompt);
    }

    // 正常场景：成功收藏 Prompt
    @Test
    void testAddFavorite_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(promptRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testPrompt));
        when(favoriteRepository.existsByUser_IdAndPrompt_Id(1L, 1L)).thenReturn(false);
        when(favoriteRepository.save(any(Favorite.class))).thenReturn(testFavorite);

        FavoriteVO result = favoriteService.addFavorite(1L, 1L);

        assertNotNull(result);
        assertEquals("测试 Prompt", result.getPromptTitle());
        verify(promptRepository, times(1)).incrementFavoriteCount(1L);
    }

    // 异常场景：用户不存在
    @Test
    void testAddFavorite_UserNotFound() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(BusinessException.class, () -> {
            favoriteService.addFavorite(999L, 1L);
        });
    }

    // 异常场景：Prompt 不存在
    @Test
    void testAddFavorite_PromptNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(promptRepository.findByIdAndIsDeletedFalse(999L)).thenReturn(Optional.empty());

        assertThrows(BusinessException.class, () -> {
            favoriteService.addFavorite(1L, 999L);
        });
    }

    // 异常场景：已经收藏过
    @Test
    void testAddFavorite_AlreadyFavorited() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(promptRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testPrompt));
        when(favoriteRepository.existsByUser_IdAndPrompt_Id(1L, 1L)).thenReturn(true);

        assertThrows(BusinessException.class, () -> {
            favoriteService.addFavorite(1L, 1L);
        });
    }

    // 正常场景：取消收藏
    @Test
    void testRemoveFavorite_Success() {
        when(favoriteRepository.findByUser_IdAndPrompt_Id(1L, 1L)).thenReturn(Optional.of(testFavorite));

        favoriteService.removeFavorite(1L, 1L);

        verify(favoriteRepository, times(1)).delete(testFavorite);
        verify(promptRepository, times(1)).decrementFavoriteCount(1L);
    }

    // 异常场景：未收藏该 Prompt
    @Test
    void testRemoveFavorite_NotFavorited() {
        when(favoriteRepository.findByUser_IdAndPrompt_Id(1L, 1L)).thenReturn(Optional.empty());

        assertThrows(BusinessException.class, () -> {
            favoriteService.removeFavorite(1L, 1L);
        });
    }

    // 正常场景：查询用户的收藏列表
    @Test
    void testListUserFavorites_Success() {
        List<Favorite> favorites = new ArrayList<>();
        favorites.add(testFavorite);
        Page<Favorite> page = new PageImpl<>(favorites, PageRequest.of(0, 10), 1);

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(favoriteRepository.findByUser_IdOrderByCreateTimeDesc(eq(1L), any())).thenReturn(page);

        Page<FavoriteVO> result = favoriteService.listUserFavorites(1L, 0, 10);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
    }

    // 正常场景：检查是否已收藏
    @Test
    void testIsFavorited_True() {
        when(favoriteRepository.existsByUser_IdAndPrompt_Id(1L, 1L)).thenReturn(true);

        boolean result = favoriteService.isFavorited(1L, 1L);

        assertTrue(result);
    }

    // 正常场景：检查是否已收藏（未收藏）
    @Test
    void testIsFavorited_False() {
        when(favoriteRepository.existsByUser_IdAndPrompt_Id(1L, 1L)).thenReturn(false);

        boolean result = favoriteService.isFavorited(1L, 1L);

        assertFalse(result);
    }
}
