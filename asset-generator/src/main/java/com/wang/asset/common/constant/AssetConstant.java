package com.wang.asset.common.constant;

/**
 * 业务常量定义
 */
public final class AssetConstant {

    private AssetConstant() {}

    /** 单用户每分钟最大生成数 */
    public static final int RATE_LIMIT_PER_USER = 5;

    /** 全局最大并发生成数 */
    public static final int MAX_CONCURRENT_GENERATE = 10;

    /** 图片缓存最大数量 */
    public static final int IMAGE_CACHE_MAX_SIZE = 100;

    /** IP 限流：每分钟最大请求数 */
    public static final int IP_RATE_LIMIT = 20;

    /** 图片最大尺寸（像素） */
    public static final int IMAGE_MAX_SIZE = 2048;

    /** 提示词最大长度 */
    public static final int PROMPT_MAX_LENGTH = 200;

    /** 素材等级范围 */
    public static final int LEVEL_MIN = 1;
    public static final int LEVEL_MAX = 5;

    /** 角色动画默认帧数 */
    public static final int DEFAULT_ANIMATION_FRAMES = 8;
}