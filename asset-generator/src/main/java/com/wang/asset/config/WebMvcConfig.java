package com.wang.asset.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置
 * 配置静态资源映射，将前端页面嵌入 Spring Boot
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 前端静态页面
        registry.addResourceHandler("/")
                .addResourceLocations("classpath:/static/");

        // 生成的图片资源
        registry.addResourceHandler("/images/**")
                .addResourceLocations("file:images/");
    }
}