package com.nuaa.ai_prompthub.service;

import com.nuaa.ai_prompthub.vo.FollowVO;
import java.util.List;

// 关注服务接口
public interface FollowService {

    // 关注作者
    FollowVO followAuthor(Long followerId, Long authorId);

    // 取消关注
    void unfollowAuthor(Long followerId, Long authorId);

    // 查询我关注的作者列表
    List<FollowVO> listFollowing(Long followerId);

    // 查询我的粉丝列表
    List<FollowVO> listFollowers(Long authorId);

    // 检查是否已关注
    boolean isFollowing(Long followerId, Long authorId);
}
