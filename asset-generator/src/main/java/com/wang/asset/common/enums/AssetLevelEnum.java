package com.wang.asset.common.enums;

import lombok.Getter;

/**
 * 素材等级枚举
 * 等级影响边框特效的华丽程度
 */
@Getter
public enum AssetLevelEnum {

    LEVEL_1(1, "普通", "无特效边框"),
    LEVEL_2(2, "优秀", "绿色光效边框"),
    LEVEL_3(3, "稀有", "蓝色光效边框"),
    LEVEL_4(4, "史诗", "紫色光效边框"),
    LEVEL_5(5, "传说", "金色光效边框");

    private final int level;
    private final String name;
    private final String description;

    AssetLevelEnum(int level, String name, String description) {
        this.level = level;
        this.name = name;
        this.description = description;
    }

    /**
     * 根据 level 获取枚举
     */
    public static AssetLevelEnum fromLevel(int level) {
        for (AssetLevelEnum e : values()) {
            if (e.level == level) {
                return e;
            }
        }
        throw new IllegalArgumentException("无效等级: " + level);
    }
}