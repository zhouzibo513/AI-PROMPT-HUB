package com.nuaa.ai_prompthub.service;

import com.nuaa.ai_prompthub.vo.FavoriteVO;
import org.springframework.data.domain.Page;

// 收藏服务接口
public interface FavoriteService {

    // 收藏 Prompt
    FavoriteVO addFavorite(Long userId, Long promptId);

    // 取消收藏
    void removeFavorite(Long userId, Long promptId);

    // 查询用户的收藏列表（分页）
    Page<FavoriteVO> listUserFavorites(Long userId, int page, int size);

    // 检查用户是否已收藏某 Prompt
    boolean isFavorited(Long userId, Long promptId);
}
