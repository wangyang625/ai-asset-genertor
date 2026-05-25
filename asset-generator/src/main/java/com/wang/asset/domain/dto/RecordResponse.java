package com.wang.asset.domain.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 生成记录响应
 */
@Data
public class RecordResponse {

    private Long id;
    private String userPrompt;
    private String imageUrl;
    private String assetType;
    private Integer level;
    private LocalDateTime createTime;
}