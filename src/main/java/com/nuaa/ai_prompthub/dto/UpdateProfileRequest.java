package com.nuaa.ai_prompthub.dto;

import lombok.Data;

// 修改个人信息请求 DTO——所有字段可选，只更新传来的字段
@Data
public class UpdateProfileRequest {
    private String nickname;
    private String email;
    private String avatar;
    private String bio;
}
