package com.yao.management.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry
                // 所有接口都应用此跨域规则
                .addMapping("/**")
                // 允许携带 Cookie
                .allowCredentials(true)
                // 允许任意源跨域；因已开启凭证，不能用 allowedOrigins("*")，否则报错
                .allowedOriginPatterns("*")
                //允许跨域的HTTP 方法，必须含 OPTIONS（预检请求）
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                //或者放行全部
                .allowedMethods("*")
                // 允许前端携带任意请求头
                .allowedHeaders("*")
                // 预检结果缓存 1 小时，减少重复 OPTIONS 请求
                .maxAge(3600);
    }
}

