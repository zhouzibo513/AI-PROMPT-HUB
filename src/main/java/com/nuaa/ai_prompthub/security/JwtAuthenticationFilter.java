package com.nuaa.ai_prompthub.security;

import com.nuaa.ai_prompthub.entity.AppUser;
import com.nuaa.ai_prompthub.repository.AppUserRepository;
import io.jsonwebtoken.Claims;
import java.io.IOException;
import java.util.Optional;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.annotation.Nonnull;
//import org.springframework.http.HttpHeaders;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

// JWT 认证过滤器
// 责任：从请求头解析 JWT，校验有效性并在 SecurityContext 中设置认证信息。
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final JwtTokenUtil jwtTokenUtil;
    private final AppUserRepository userRepository;

    public JwtAuthenticationFilter(JwtTokenUtil jwtTokenUtil, AppUserRepository userRepository) {
        this.jwtTokenUtil = jwtTokenUtil;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(@Nonnull HttpServletRequest request, @Nonnull HttpServletResponse response, @Nonnull FilterChain filterChain)
        throws ServletException, IOException {

        String header = jwtTokenUtil.getHeader();
        String authHeader = request.getHeader(header);

        if (StringUtils.hasText(authHeader)) {
            try {
                // 去除 "Bearer " 前缀，提取纯 Token
                String token = authHeader;
                String prefix = jwtTokenUtil.getPrefix();
                if (authHeader.startsWith(prefix + " ")) {
                    token = authHeader.substring((prefix + " ").length());
                }
                
                Claims claims = jwtTokenUtil.parseToken(token);
                if (claims != null && !jwtTokenUtil.isTokenExpired(token)) {
                    Long userId = jwtTokenUtil.getUserIdFromToken(token);
                    Optional<AppUser> userOpt = userRepository.findById(userId);
                    if (userOpt.isPresent()) {
                        AppUser appUser = userOpt.get();
                        // 检查账号是否被禁用
                        if (!appUser.isEnabled()) {
                            filterChain.doFilter(request, response);
                            return;
                        }
                        // 从数据库角色构造权限列表，前缀 "ROLE_" 保持一致
                        java.util.List<SimpleGrantedAuthority> authorities = java.util.List.of(
                            new SimpleGrantedAuthority(appUser.getRole()));
                        // 将 AppUser 实体作为 principal 存入 SecurityContext，
                        // 控制器可直接通过 @AuthenticationPrincipal AppUser 获取完整用户信息（含 ID）
                        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                            appUser, null, authorities);
                        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(authentication);
                    }
                }
            } catch (Exception ex) {
                // Token 无效或解析失败，忽略并让后续安全机制处理（如返回 401）
                logger.debug("JWT 解析失败: {}", ex.getMessage());
            }
        }

        filterChain.doFilter(request, response);
    }
}


