package com.wang.asset.common.enums;

import lombok.Getter;

/**
 * 素材类型枚举
 */
@Getter
public enum AssetTypeEnum {

    CHARACTER(1L, "角色"),
    UI(2L, "UI"),
    ITEM(3L, "道具");

    private final Long code;
    private final String desc;

    AssetTypeEnum(Long code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据 code 获取枚举
     */
    public static AssetTypeEnum fromCode(Long code) {
        for (AssetTypeEnum type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("未知素材类型: " + code);
    }
    public static Long getCodeByDesc(String desc) {
        for (AssetTypeEnum type : values()) {
            if (type.desc.equals(desc)) {
                return type.getCode();
            }
        }
        throw new IllegalArgumentException("错误：未知的素材类型描述：" + desc);
    }
}