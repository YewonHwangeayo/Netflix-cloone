package com.netflix.clone.demo.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    public static final String BEARER_AUTH = "bearer-jwt";

    @Bean
    public OpenAPI netflixCloneOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Netflix Clone API")
                        .description("로컬 개발용 REST API (JWT 보호 엔드포인트는 Authorize에 Bearer 토큰 입력)")
                        .version("v1"))
                .components(new Components().addSecuritySchemes(BEARER_AUTH, new SecurityScheme()
                        .name(BEARER_AUTH)
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")
                        .description("로그인 응답의 `token` 값을 입력 (Bearer 접두어 없이 토큰만)")));
    }
}
