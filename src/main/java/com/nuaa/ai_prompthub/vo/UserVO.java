package com.nuaa.ai_prompthub.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

// 用户视图对象（VO）—— 管理员用户管理返回
@Data
@Schema(description = "用户信息（管理员视角）")
public class UserVO {

    @Schema(description = "用户ID", example = "1")
    private Long id;

    @Schema(description = "用户名", example = "admin")
    private String username;

    @Schema(description = "昵称", example = "管理员")
    private String nickname;

    @Schema(description = "邮箱", example = "admin@example.com")
    private String email;

    @Schema(description = "头像URL")
    private String avatar;

    @Schema(description = "角色", example = "ROLE_ADMIN")
    private String role;

    @Schema(description = "是否启用", example = "true")
    private boolean enabled;

    @Schema(description = "最后登录时间")
    private LocalDateTime lastLoginTime;

    @Schema(description = "注册时间")
    private LocalDateTime createTime;
}
