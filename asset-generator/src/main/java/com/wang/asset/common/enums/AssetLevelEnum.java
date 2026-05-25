package com.wang.asset.common.enums;

import lombok.Getter;

@Getter
public enum AssetLevelEnum {
    
    LEVEL_1(1, "普通", "#C0C0C0", 2, "2px solid #C0C0C0"),
    LEVEL_2(2, "优秀", "#4169E1", 3, "3px solid #4169E1"),
    LEVEL_3(3, "稀有", "#9932CC", 3, "3px solid #9932CC"),
    LEVEL_4(4, "史诗", "#FFD700", 4, "4px solid #FFD700"),
    LEVEL_5(5, "传说", "#FF4500", 5, "5px solid #FF4500");
    
    private final int level;
    private final String name;
    private final String borderColor;
    private final int borderWidth;
    private final String borderStyle;
    
    AssetLevelEnum(int level, String name, String borderColor, 
                   int borderWidth, String borderStyle) {
        this.level = level;
        this.name = name;
        this.borderColor = borderColor;
        this.borderWidth = borderWidth;
        this.borderStyle = borderStyle;
    }
    
    public static AssetLevelEnum fromLevel(int level) {
        for (AssetLevelEnum e : values()) {
            if (e.level == level) return e;
        }
        return LEVEL_1;
    }
}