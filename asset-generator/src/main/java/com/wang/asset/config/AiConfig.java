package com.wang.asset.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 通义万相 AI 配置
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "ai")
public class AiConfig {

    /** 阿里百炼 API Key */
    private String apiKey;

    /** 文生图模型名称 */
    private String model;
}