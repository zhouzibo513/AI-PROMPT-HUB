package com.nuaa.ai_prompthub.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Swagger / OpenAPI 配置
// 责任：配置 Swagger UI 的文档标题，并注册 JWT Bearer 认证方案，让前端在 Swagger UI 中直接粘贴 Token 测试。
@Configuration
public class OpenAPIConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("PromptHub API")
                .version("1.0.0")
                .description("AI Prompt 共享与管理平台接口文档"))
            // 全局注册 Bearer 认证方案
            .addSecurityItem(new SecurityRequirement().addList("Bearer Authentication"))
            .components(new Components()
                .addSecuritySchemes("Bearer Authentication",
                    new SecurityScheme()
                        .name("Bearer Authentication")
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")
                        .description("在下方输入 JWT Token（不含 Bearer 前缀，粘贴完整 Token 即可）")));
    }
}
