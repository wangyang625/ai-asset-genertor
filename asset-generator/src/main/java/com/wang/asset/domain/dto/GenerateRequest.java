package com.wang.asset.domain.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import javax.validation.constraints.*;

/**
 * 素材生成请求
 */
@Data
public class GenerateRequest {

    @NotBlank(message = "描述内容不能为空")
    @Size(max = 200, message = "描述内容不能超过200字")
    private String prompt;

    @NotNull(message = "请选择风格")
    private Long styleId;

    @NotNull(message = "请选择尺寸")
    private Long sizeId;

    @NotNull(message = "请选择等级")
    @Min(value = 1, message = "等级最小为1")
    @Max(value = 5, message = "等级最大为5")
    private Integer level;

    @NotBlank(message = "请选择素材类型")
    private String assetType;
}