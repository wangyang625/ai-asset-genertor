package com.wang.asset.common.enums;

import lombok.Getter;

/**
 * 素材类型枚举
 */
@Getter
public enum AssetTypeEnum {

    CHARACTER("character", "角色"),
    UI("ui", "UI"),
    ITEM("item", "道具");

    private final String code;
    private final String desc;

    AssetTypeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据 code 获取枚举
     */
    public static AssetTypeEnum fromCode(String code) {
        for (AssetTypeEnum type : values()) {
            if (type.code.equalsIgnoreCase(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("未知素材类型: " + code);
    }
}