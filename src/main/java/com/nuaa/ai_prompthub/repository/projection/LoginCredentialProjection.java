package com.nuaa.ai_prompthub.repository.projection;

// 登录凭证投影：仅返回登录校验所需字段，避免查询整行用户数据
public interface LoginCredentialProjection {

    Long getId();

    String getPassword();

    String getRole();
}

