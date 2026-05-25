package com.wang.asset.common.constant;

/**
 * Redis Key 常量定义
 * 统一管理所有 Redis 的 key，避免硬编码
 */
public final class RedisConstant {

    private RedisConstant() {}

    /** Key 前缀 */
    private static final String PREFIX = "asset:";

    // ========== 限流相关 ==========

    /** 用户生成频率限制 key，格式: asset:rate:user:{userId} */
    public static final String RATE_LIMIT_USER = PREFIX + "rate:user:";

    /** IP 请求频率限制 key，格式: asset:rate:ip:{ip} */
    public static final String RATE_LIMIT_IP = PREFIX + "rate:ip:";

    /** 并发控制 key */
    public static final String CONCURRENT_GENERATE = PREFIX + "concurrent:generate";

    // ========== 缓存相关 ==========

    /** 风格列表缓存 key */
    public static final String CACHE_STYLE_LIST = PREFIX + "cache:style:list";

    /** 尺寸列表缓存 key */
    public static final String CACHE_SIZE_LIST = PREFIX + "cache:size:list";

    /** 图片缓存 key，格式: asset:cache:image:{md5(prompt+params)} */
    public static final String CACHE_IMAGE = PREFIX + "cache:image:";

    // ========== 过期时间（秒） ==========

    /** 限流窗口：60秒 */
    public static final long RATE_LIMIT_EXPIRE = 60;

    /** 风格/尺寸缓存：1小时 */
    public static final long CONFIG_CACHE_EXPIRE = 3600;

    /** 图片缓存：24小时 */
    public static final long IMAGE_CACHE_EXPIRE = 86400;
}