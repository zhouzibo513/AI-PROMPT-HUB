package com.nuaa.ai_prompthub.service.impl;

import com.nuaa.ai_prompthub.dto.AuthRequest;
import com.nuaa.ai_prompthub.dto.AuthResponse;
import com.nuaa.ai_prompthub.dto.RegisterRequest;
import com.nuaa.ai_prompthub.dto.UpdateProfileRequest;
import com.nuaa.ai_prompthub.entity.AppUser;
import com.nuaa.ai_prompthub.entity.LoginLog;
import com.nuaa.ai_prompthub.exception.BusinessException;
import com.nuaa.ai_prompthub.repository.AppUserRepository;
import com.nuaa.ai_prompthub.repository.LoginLogRepository;
import com.nuaa.ai_prompthub.repository.projection.LoginCredentialProjection;
import com.nuaa.ai_prompthub.security.JwtTokenUtil;
import com.nuaa.ai_prompthub.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

// 认证服务实现
@Service
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final AppUserRepository userRepository;
    private final JwtTokenUtil jwtTokenUtil;
    private final BCryptPasswordEncoder passwordEncoder;
    private final LoginLogRepository loginLogRepository;
    private final HttpServletRequest httpServletRequest;

    public AuthServiceImpl(AppUserRepository userRepository,
                           JwtTokenUtil jwtTokenUtil,
                           BCryptPasswordEncoder passwordEncoder,
                           LoginLogRepository loginLogRepository,
                           HttpServletRequest httpServletRequest) {
        this.userRepository = userRepository;
        this.jwtTokenUtil = jwtTokenUtil;
        this.passwordEncoder = passwordEncoder;
        this.loginLogRepository = loginLogRepository;
        this.httpServletRequest = httpServletRequest;
    }

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // 基本校验
        if (request.getUsername() == null || request.getUsername().isBlank()) {
            throw new IllegalArgumentException("用户名不能为空");
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new IllegalArgumentException("密码不能为空");
        }

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalStateException("用户名已存在");
        }
        if (request.getEmail() != null && userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalStateException("邮箱已被占用");
        }

        AppUser u = new AppUser();
        u.setUsername(request.getUsername());
        u.setPassword(passwordEncoder.encode(request.getPassword()));
        u.setEmail(request.getEmail());
        u.setNickname(request.getNickname());
        u.setRole("ROLE_USER");
        u.setEnabled(true);
        u.setLastLoginTime(null);

        userRepository.save(u);

        Map<String, Object> extra = new HashMap<>();
        extra.put("role", u.getRole());

        String token = jwtTokenUtil.generateToken(u.getId(), u.getUsername(), extra);
        return buildAuthResponse(token, u);
    }

    @Override
    @Transactional
    public AuthResponse login(AuthRequest request) {
        LoginCredentialProjection credential = userRepository.findLoginCredentialByUsername(request.getUsername())
            .orElse(null);
        if (credential == null) {
            saveLoginLog((Long) null, request.getUsername(), "FAIL");
            throw new BusinessException(401, "用户名或密码错误");
        }
        if (!passwordEncoder.matches(request.getPassword(), credential.getPassword())) {
            saveLoginLog(credential.getId(), request.getUsername(), "FAIL");
            throw new BusinessException(401, "用户名或密码错误");
        }

        // 更新最后登录时间
        userRepository.updateLastLoginTime(credential.getId(), LocalDateTime.now());

        saveLoginLog(credential.getId(), request.getUsername(), "SUCCESS");

        Map<String, Object> extra = new HashMap<>();
        extra.put("role", credential.getRole());

        String token = jwtTokenUtil.generateToken(credential.getId(), request.getUsername(), extra);

        // 登录时也需要加载完整用户信息以填充 nickname/email/avatar/bio
        AppUser u = userRepository.findById(credential.getId()).orElse(null);
        return buildAuthResponse(token, u);
    }

    @Override
    @Transactional
    public AuthResponse updateProfile(Long userId, UpdateProfileRequest request) {
        AppUser u = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));

        if (request.getNickname() != null) u.setNickname(request.getNickname().trim());
        if (request.getEmail() != null) {
            String email = request.getEmail().trim();
            if (!email.equals(u.getEmail()) && userRepository.existsByEmail(email)) {
                throw new BusinessException("邮箱已被占用");
            }
            u.setEmail(email);
        }
        if (request.getAvatar() != null) u.setAvatar(request.getAvatar().trim());
        if (request.getBio() != null) u.setBio(request.getBio().trim());

        userRepository.save(u);
        log.info("用户 {} 更新了个人信息", u.getUsername());

        // 重新生成 token（nickname 等字段不存 JWT，但前端需要最新信息）
        Map<String, Object> extra = new HashMap<>();
        extra.put("role", u.getRole());
        String token = jwtTokenUtil.generateToken(u.getId(), u.getUsername(), extra);
        return buildAuthResponse(token, u);
    }

    // 构建 AuthResponse，包含完整用户资料
    private AuthResponse buildAuthResponse(String token, AppUser u) {
        AuthResponse resp = new AuthResponse();
        resp.setToken(token);
        if (u != null) {
            resp.setUserId(u.getId());
            resp.setUsername(u.getUsername());
            resp.setRole(u.getRole());
            resp.setNickname(u.getNickname());
            resp.setEmail(u.getEmail());
            resp.setAvatar(u.getAvatar());
            resp.setBio(u.getBio());
        }
        return resp;
    }

    // 保存登录日志（使用独立事务，避免被主事务回滚）
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    private void saveLoginLog(Long userId, String username, String status) {
        LoginLog log = new LoginLog();
        if (userId != null) {
            log.setUser(userRepository.getReferenceById(userId));
        }
        log.setUsername(username);
        // 从请求中获取客户端 IP
        log.setLoginIp(httpServletRequest.getRemoteAddr());
        log.setLoginStatus(status);
        loginLogRepository.save(log);
    }

    @Override
    public void changePasswordByUsername(String username, String oldPassword, String newPassword) {
        AppUser u = userRepository.findByUsername(username)
            .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        if (!passwordEncoder.matches(oldPassword, u.getPassword())) {
            throw new IllegalArgumentException("旧密码不正确");
        }
        if (newPassword == null || newPassword.isBlank()) {
            throw new IllegalArgumentException("新密码不能为空");
        }
        if (newPassword.length() < 6) {
            throw new IllegalArgumentException("新密码长度不能少于6位");
        }
        u.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(u);
    }

    @Override
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        AppUser u = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        if (!passwordEncoder.matches(oldPassword, u.getPassword())) {
            throw new IllegalArgumentException("旧密码不正确");
        }
        u.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(u);
    }
}

