package com.nuaa.ai_prompthub.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.nuaa.ai_prompthub.dto.AuthRequest;
import com.nuaa.ai_prompthub.dto.AuthResponse;
import com.nuaa.ai_prompthub.dto.RegisterRequest;
import com.nuaa.ai_prompthub.entity.AppUser;
//import com.nuaa.ai_prompthub.entity.LoginLog;
import com.nuaa.ai_prompthub.repository.AppUserRepository;
import com.nuaa.ai_prompthub.repository.LoginLogRepository;
import com.nuaa.ai_prompthub.repository.projection.LoginCredentialProjection;
import com.nuaa.ai_prompthub.security.JwtTokenUtil;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Optional;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//import org.slf4j.Logger;
@Slf4j
class AuthServiceImplTest {

    @Mock
    private AppUserRepository userRepository;

    @Mock
    private JwtTokenUtil jwtTokenUtil;

    @Mock
    private LoginLogRepository loginLogRepository;

    @Mock
    private HttpServletRequest httpServletRequest;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @InjectMocks
    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        when(httpServletRequest.getRemoteAddr()).thenReturn("127.0.0.1");
        authService = new AuthServiceImpl(userRepository, jwtTokenUtil, passwordEncoder, loginLogRepository, httpServletRequest);
    }

    // 注册成功
    @Test
    void testRegisterSuccess() {
        RegisterRequest req = new RegisterRequest();
        req.setUsername("testuser");
        req.setPassword("pass123");
        req.setEmail("test@example.com");

        when(userRepository.existsByUsername("testuser")).thenReturn(false);
        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);

        AppUser saved = new AppUser();
        saved.setId(1L);
        saved.setUsername("testuser");
        saved.setPassword(passwordEncoder.encode("pass123"));
        saved.setEmail("test@example.com");

        when(userRepository.save(any(AppUser.class))).thenAnswer(invocation -> {
            AppUser user = invocation.getArgument(0);
            user.setId(1L);
            return user;
        });
        when(jwtTokenUtil.generateToken(eq(1L), eq("testuser"), anyMap())).thenReturn("Bearer token");

        AuthResponse resp = authService.register(req);

        assertNotNull(resp);
        assertEquals(1L, resp.getUserId());
        assertEquals("testuser", resp.getUsername());
        assertTrue(resp.getToken().startsWith("Bearer"));
    }

    // 登录失败：用户名不存在
    @Test
    void testLoginUserNotFound() {
        AuthRequest req = new AuthRequest();
        req.setUsername("nouser");
        req.setPassword("x");

        when(userRepository.findByUsername("nouser")).thenReturn(Optional.empty());

        assertThrows(com.nuaa.ai_prompthub.exception.BusinessException.class, () -> authService.login(req));
    }

    // 登录成功
    @Test
    void testLoginSuccess() {
        AuthRequest req = new AuthRequest();
        req.setUsername("exists");
        req.setPassword("p");

        String encodedPassword = passwordEncoder.encode("p");

        // mock 投影接口返回登录凭证
        LoginCredentialProjection credential = mock(LoginCredentialProjection.class);
        when(credential.getId()).thenReturn(2L);
        when(credential.getPassword()).thenReturn(encodedPassword);

        when(userRepository.findLoginCredentialByUsername("exists")).thenReturn(Optional.of(credential));
        // login 方法现在需要加载完整 AppUser 以填充 nickname/email 等字段
        AppUser fullUser = new AppUser();
        fullUser.setId(2L);
        fullUser.setUsername("exists");
        fullUser.setRole("ROLE_USER");
        when(userRepository.findById(2L)).thenReturn(Optional.of(fullUser));
        when(jwtTokenUtil.generateToken(eq(2L), eq("exists"), anyMap())).thenReturn("Bearer token");

        AuthResponse resp = authService.login(req);

        assertNotNull(resp);
        assertEquals(2L, resp.getUserId());
        assertEquals("exists", resp.getUsername());
    }

    // 修改密码失败：旧密码错误
    @Test
    void testChangePasswordOldMismatch() {
        AppUser u = new AppUser();
        u.setId(3L);
        u.setPassword(passwordEncoder.encode("old"));

        when(userRepository.findById(3L)).thenReturn(Optional.of(u));

        assertThrows(IllegalArgumentException.class, () -> authService.changePassword(3L, "wrong", "newpass"));
    }

    // 修改密码成功
    @Test
    void testChangePasswordSuccess() {
        AppUser u = new AppUser();
        u.setId(4L);
        u.setPassword(passwordEncoder.encode("old"));

        when(userRepository.findById(4L)).thenReturn(Optional.of(u));
        when(userRepository.save(any(AppUser.class))).thenReturn(u);

        authService.changePassword(4L, "old", "newpass");

        verify(userRepository, times(1)).save(any(AppUser.class));
    }
}

