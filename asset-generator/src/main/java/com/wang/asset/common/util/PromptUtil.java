package com.wang.asset.common.util;

import com.wang.asset.common.enums.AssetTypeEnum;
import org.springframework.stereotype.Component;

/**
 * 提示词构建工具
 * 负责将用户输入、风格模板、横版朝向、PNG格式要求拼接为完整提示词
 */
@Component
public class PromptUtil {

    /** 横版朝向后缀 */
    private static final String LANDSCAPE_SUFFIX = ", side-scrolling perspective, facing right";

    /** PNG 格式后缀 */
    private static final String PNG_SUFFIX = ", PNG format, transparent background, game asset";

    /** 素材类型描述映射 */
    private static final String TYPE_PREFIX_CHARACTER = "game character sprite, ";
    private static final String TYPE_PREFIX_UI = "game UI element, ";
    private static final String TYPE_PREFIX_ITEM = "game item prop, ";

    /**
     * 构建完整提示词
     *
     * @param userPrompt   用户原始描述
     * @param stylePrompt  风格提示词模板
     * @param assetType    素材类型
     * @param vectorPrompt 向量检索补充的优化提示词（可为 null）
     * @return 拼接后的完整提示词
     */
    public String buildFinalPrompt(String userPrompt, String stylePrompt,
                                    AssetTypeEnum assetType, String vectorPrompt) {
        StringBuilder sb = new StringBuilder();

        // 1. 素材类型前缀
        sb.append(getTypePrefix(assetType));

        // 2. 用户原始描述
        sb.append(userPrompt);

        // 3. 风格模板
        if (stylePrompt != null && !stylePrompt.isBlank()) {
            sb.append(", ").append(stylePrompt);
        }

        // 4. 向量检索优化提示词
        if (vectorPrompt != null && !vectorPrompt.isBlank()) {
            sb.append(", ").append(vectorPrompt);
        }

        // 5. 横版朝向
        sb.append(LANDSCAPE_SUFFIX);

        // 6. PNG 格式要求
        sb.append(PNG_SUFFIX);

        return sb.toString();
    }

    /**
     * 获取素材类型前缀
     */
    private String getTypePrefix(AssetTypeEnum type) {
        return switch (type) {
            case CHARACTER -> TYPE_PREFIX_CHARACTER;
            case UI -> TYPE_PREFIX_UI;
            case ITEM -> TYPE_PREFIX_ITEM;
        };
    }

    /**
     * 校验提示词内容
     * @return 校验通过返回 true
     */
    public boolean validatePrompt(String prompt) {
        return prompt != null && !prompt.isBlank() && prompt.length() <= 200;
    }
}