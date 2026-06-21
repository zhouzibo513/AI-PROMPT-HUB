package com.nuaa.ai_prompthub.service;

import com.nuaa.ai_prompthub.dto.CommentDTO;
import com.nuaa.ai_prompthub.vo.CommentVO;
import org.springframework.data.domain.Page;

// 评论服务接口
public interface CommentService {

    // 发布评论
    CommentVO addComment(Long userId, Long promptId, CommentDTO dto);

    // 删除评论（逻辑删除）
    void deleteComment(Long commentId, Long currentUserId);

    // 查询某 Prompt 的评论列表（分页）
    Page<CommentVO> listPromptComments(Long promptId, int page, int size);

    // 查询用户的评论历史（分页）
    Page<CommentVO> listUserComments(Long userId, int page, int size);
}
