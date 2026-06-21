package com.nuaa.ai_prompthub.controller;

import com.nuaa.ai_prompthub.command.AdminCommandInvoker;
import com.nuaa.ai_prompthub.command.GenericAdminCommand;
import com.nuaa.ai_prompthub.common.Result;
import com.nuaa.ai_prompthub.entity.AppUser;
import com.nuaa.ai_prompthub.exception.BusinessException;
import com.nuaa.ai_prompthub.repository.AppUserRepository;
import com.nuaa.ai_prompthub.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

// 用户管理控制器（管理员专用）
// 命令模式：所有管理员写操作通过 GenericAdminCommand 封装，由 AdminCommandInvoker 统一执行和审计
@RestController
@RequestMapping("/api/users")
@Tag(name = "用户管理", description = "管理员用户管理接口：列表查询、封禁解封、角色变更")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    private final AppUserRepository userRepository;
    private final AdminCommandInvoker commandInvoker;

    // 允许排序的字段白名单，防止非法列名注入
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
        "id", "username", "nickname", "email", "role", "createTime", "lastLoginTime");

    public UserController(AppUserRepository userRepository, AdminCommandInvoker commandInvoker) {
        this.userRepository = userRepository;
        this.commandInvoker = commandInvoker;
    }

    // 将 AppUser 实体转换为 UserVO
    private UserVO toVO(AppUser user) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setEmail(user.getEmail());
        vo.setAvatar(user.getAvatar());
        vo.setRole(user.getRole());
        vo.setEnabled(user.isEnabled());
        vo.setLastLoginTime(user.getLastLoginTime());
        vo.setCreateTime(user.getCreateTime());
        return vo;
    }

    // 分页查询用户列表（支持关键词搜索）
    @Operation(summary = "查询用户列表", description = "管理员分页查询所有用户，支持按用户名/昵称/邮箱搜索")
    @Transactional(readOnly = true)
    @GetMapping("/admin")
    public ResponseEntity<Result<Page<UserVO>>> listUsers(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size,
            @RequestParam(defaultValue = "createTime") String sortBy,
            @RequestParam(defaultValue = "DESC") String direction) {

        // 校验排序字段白名单，防止非法列名注入
        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new BusinessException("不支持的排序字段: " + sortBy);
        }
        Sort sort = Sort.by(Sort.Direction.fromString(direction), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<AppUser> userPage;
        if (keyword != null && !keyword.isBlank()) {
            String kw = "%" + keyword.trim() + "%";
            userPage = userRepository.searchByKeyword(kw, pageable);
        } else {
            userPage = userRepository.findAll(pageable);
        }

        Page<UserVO> voPage = userPage.map(this::toVO);
        return ResponseEntity.ok(Result.ok(voPage));
    }

    // 封禁 / 解封用户
    @Operation(summary = "封禁/解封用户", description = "切换用户的启用状态，不允许封禁自己")
    @PutMapping("/admin/{id}/status")
    public ResponseEntity<Result<UserVO>> toggleUserStatus(
            @PathVariable Long id,
            @RequestParam boolean enabled,
            @AuthenticationPrincipal AppUser currentUser) {

        if (currentUser.getId().equals(id)) {
            throw new BusinessException("不能修改自己的账号状态");
        }

        String action = enabled ? "解封" : "封禁";
        GenericAdminCommand<UserVO> command = new GenericAdminCommand<>(
                "ToggleUserStatus",
                action + "用户 #" + id,
                () -> {
                    AppUser user = userRepository.findById(id)
                            .orElseThrow(() -> new BusinessException("用户不存在，ID=" + id));
                    user.setEnabled(enabled);
                    AppUser saved = userRepository.save(user);
                    return toVO(saved);
                }
        );
        UserVO result = commandInvoker.execute(command, currentUser.getUsername());
        return ResponseEntity.ok(Result.ok(enabled ? "已解封" : "已封禁", result));
    }

    // 修改用户角色
    @Operation(summary = "修改用户角色", description = "修改指定用户的角色（ROLE_USER / ROLE_ADMIN），不允许修改自己")
    @PutMapping("/admin/{id}/role")
    public ResponseEntity<Result<UserVO>> changeUserRole(
            @PathVariable Long id,
            @RequestParam String role,
            @AuthenticationPrincipal AppUser currentUser) {

        if (currentUser.getId().equals(id)) {
            throw new BusinessException("不能修改自己的角色");
        }

        if (!role.equals("ROLE_USER") && !role.equals("ROLE_ADMIN")) {
            throw new BusinessException("非法角色，只支持 ROLE_USER 或 ROLE_ADMIN");
        }

        GenericAdminCommand<UserVO> command = new GenericAdminCommand<>(
                "ChangeUserRole",
                "修改用户 #" + id + " 角色 → " + role,
                () -> {
                    AppUser user = userRepository.findById(id)
                            .orElseThrow(() -> new BusinessException("用户不存在，ID=" + id));
                    user.setRole(role);
                    AppUser saved = userRepository.save(user);
                    return toVO(saved);
                }
        );
        UserVO result = commandInvoker.execute(command, currentUser.getUsername());
        return ResponseEntity.ok(Result.ok("角色已更新", result));
    }
}
