package com.wang.asset.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置
 * 将图片存储目录映射为静态资源
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Value("${app.storage.image-path}")
    private String imagePath;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 前端静态页面
        registry.addResourceHandler("/")
                .addResourceLocations("classpath:/static/");

        // 生成的图片资源（D盘映射）
        registry.addResourceHandler("/images/**")
                .addResourceLocations("file:" + imagePath);
    }
}