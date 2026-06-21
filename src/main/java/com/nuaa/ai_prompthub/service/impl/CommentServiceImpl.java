package com.nuaa.ai_prompthub.service.impl;

import com.nuaa.ai_prompthub.dto.CommentDTO;
import com.nuaa.ai_prompthub.entity.AppUser;
import com.nuaa.ai_prompthub.entity.Comment;
import com.nuaa.ai_prompthub.entity.Prompt;
import com.nuaa.ai_prompthub.exception.BusinessException;
import com.nuaa.ai_prompthub.mq.NotificationProducer;
import com.nuaa.ai_prompthub.repository.AppUserRepository;
import com.nuaa.ai_prompthub.repository.CommentRepository;
import com.nuaa.ai_prompthub.repository.PromptRepository;
import com.nuaa.ai_prompthub.service.CommentService;
import com.nuaa.ai_prompthub.vo.CommentVO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// 评论服务实现类
@Service
@Transactional
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final AppUserRepository userRepository;
    private final PromptRepository promptRepository;
    private final NotificationProducer notificationProducer;

    public CommentServiceImpl(
        CommentRepository commentRepository,
        AppUserRepository userRepository,
        PromptRepository promptRepository,
        NotificationProducer notificationProducer) {
        this.commentRepository = commentRepository;
        this.userRepository = userRepository;
        this.promptRepository = promptRepository;
        this.notificationProducer = notificationProducer;
    }

    // 发布评论
    @Override
    public CommentVO addComment(Long userId, Long promptId, CommentDTO dto) {
        // 检查用户是否存在
        AppUser user = userRepository.findById(userId)
            .orElseThrow(() -> new BusinessException("用户不存在"));

        // 检查 Prompt 是否存在
        Prompt prompt = promptRepository.findByIdAndIsDeletedFalse(promptId)
            .orElseThrow(() -> new BusinessException("Prompt 不存在或已删除"));

        // 创建评论
        Comment comment = new Comment();
        comment.setUser(user);
        comment.setPrompt(prompt);
        comment.setContent(dto.getContent());

        Comment saved = commentRepository.save(comment);

        // 原子更新 Prompt 的评论数（避免并发丢失）
        promptRepository.incrementCommentCount(prompt.getId());

        // RabbitMQ：发送评论通知给 Prompt 作者
        Long authorId = prompt.getAuthor().getId();
        notificationProducer.sendCommentNotification(authorId, user.getUsername(), prompt.getTitle(), prompt.getId());

        return convertToVO(saved);
    }

    // 删除评论（逻辑删除）
    @Override
    public void deleteComment(Long commentId, Long currentUserId) {
        // 查询评论
        Comment comment = commentRepository.findByIdAndIsDeletedFalse(commentId)
            .orElseThrow(() -> new BusinessException("评论不存在或已删除"));

        // 权限检查：只有评论作者或管理员可以删除
        boolean isAuthor = comment.getUser().getId().equals(currentUserId);
        boolean isAdmin = userRepository.findById(currentUserId)
            .map(u -> "ROLE_ADMIN".equals(u.getRole()))
            .orElse(false);

        if (!isAuthor && !isAdmin) {
            throw new BusinessException(403, "无权删除此评论");
        }

        // 逻辑删除
        comment.setIsDeleted(true);
        commentRepository.save(comment);

        // 原子更新 Prompt 的评论数（避免并发丢失，且确保不为负数）
        promptRepository.decrementCommentCount(comment.getPrompt().getId());
    }

    // 查询某 Prompt 的评论列表（分页）
    @Override
    @Transactional(readOnly = true)
    public Page<CommentVO> listPromptComments(Long promptId, int page, int size) {
        // 检查 Prompt 是否存在
        promptRepository.findByIdAndIsDeletedFalse(promptId)
            .orElseThrow(() -> new BusinessException("Prompt 不存在或已删除"));

        Pageable pageable = PageRequest.of(page, size);
        Page<Comment> comments = commentRepository.findByPrompt_IdAndIsDeletedFalse(promptId, pageable);

        return comments.map(this::convertToVO);
    }

    // 查询用户的评论历史（分页）
    @Override
    @Transactional(readOnly = true)
    public Page<CommentVO> listUserComments(Long userId, int page, int size) {
        // 检查用户是否存在
        userRepository.findById(userId)
            .orElseThrow(() -> new BusinessException("用户不存在"));

        Pageable pageable = PageRequest.of(page, size);
        Page<Comment> comments = commentRepository.findByUser_IdAndIsDeletedFalse(userId, pageable);

        return comments.map(this::convertToVO);
    }

    // 将 Entity 转换为 VO（建造者模式）
    private CommentVO convertToVO(Comment comment) {
        return CommentVO.fromEntity(comment);
    }
}
