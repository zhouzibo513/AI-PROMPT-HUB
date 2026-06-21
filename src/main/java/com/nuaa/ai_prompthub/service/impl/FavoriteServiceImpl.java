package com.nuaa.ai_prompthub.service.impl;

import com.nuaa.ai_prompthub.entity.AppUser;
import com.nuaa.ai_prompthub.entity.Favorite;
import com.nuaa.ai_prompthub.entity.Prompt;
import com.nuaa.ai_prompthub.exception.BusinessException;
import com.nuaa.ai_prompthub.mq.NotificationProducer;
import com.nuaa.ai_prompthub.repository.AppUserRepository;
import com.nuaa.ai_prompthub.repository.FavoriteRepository;
import com.nuaa.ai_prompthub.repository.PromptRepository;
import com.nuaa.ai_prompthub.service.FavoriteService;
import com.nuaa.ai_prompthub.vo.FavoriteVO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// 收藏服务实现类
@Service
@Transactional
public class FavoriteServiceImpl implements FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final AppUserRepository userRepository;
    private final PromptRepository promptRepository;
    private final NotificationProducer notificationProducer;

    public FavoriteServiceImpl(
        FavoriteRepository favoriteRepository,
        AppUserRepository userRepository,
        PromptRepository promptRepository,
        NotificationProducer notificationProducer) {
        this.favoriteRepository = favoriteRepository;
        this.userRepository = userRepository;
        this.promptRepository = promptRepository;
        this.notificationProducer = notificationProducer;
    }

    // 收藏 Prompt
    @Override
    public FavoriteVO addFavorite(Long userId, Long promptId) {
        // 检查用户是否存在
        AppUser user = userRepository.findById(userId)
            .orElseThrow(() -> new BusinessException("用户不存在"));

        // 检查 Prompt 是否存在
        Prompt prompt = promptRepository.findByIdAndIsDeletedFalse(promptId)
            .orElseThrow(() -> new BusinessException("Prompt 不存在或已删除"));

        // 检查是否已经收藏
        if (favoriteRepository.existsByUser_IdAndPrompt_Id(userId, promptId)) {
            throw new BusinessException("已经收藏过该 Prompt");
        }

        // 创建收藏记录
        Favorite favorite = new Favorite();
        favorite.setUser(user);
        favorite.setPrompt(prompt);

        Favorite saved = favoriteRepository.save(favorite);

        // 原子更新 Prompt 的收藏数（避免并发丢失）
        promptRepository.incrementFavoriteCount(prompt.getId());

        // RabbitMQ：发送收藏通知给 Prompt 作者
        Long authorId = prompt.getAuthor().getId();
        notificationProducer.sendFavoriteNotification(authorId, user.getUsername(), prompt.getTitle(), prompt.getId());

        return convertToVO(saved);
    }

    // 取消收藏
    @Override
    public void removeFavorite(Long userId, Long promptId) {
        // 查询收藏记录
        Favorite favorite = favoriteRepository.findByUser_IdAndPrompt_Id(userId, promptId)
            .orElseThrow(() -> new BusinessException("未收藏该 Prompt"));

        // 删除收藏记录
        favoriteRepository.delete(favorite);

        // 原子更新 Prompt 的收藏数（确保不为负数）
        promptRepository.decrementFavoriteCount(favorite.getPrompt().getId());
    }

    // 查询用户的收藏列表（分页）
    @Override
    @Transactional(readOnly = true)
    public Page<FavoriteVO> listUserFavorites(Long userId, int page, int size) {
        // 检查用户是否存在
        userRepository.findById(userId)
            .orElseThrow(() -> new BusinessException("用户不存在"));

        Pageable pageable = PageRequest.of(page, size);
        Page<Favorite> favorites = favoriteRepository.findByUser_IdOrderByCreateTimeDesc(userId, pageable);

        return favorites.map(this::convertToVO);
    }

    // 检查用户是否已收藏某 Prompt
    @Override
    @Transactional(readOnly = true)
    public boolean isFavorited(Long userId, Long promptId) {
        return favoriteRepository.existsByUser_IdAndPrompt_Id(userId, promptId);
    }

    // 将 Entity 转换为 VO（建造者模式）
    private FavoriteVO convertToVO(Favorite favorite) {
        return FavoriteVO.fromEntity(favorite);
    }
}
