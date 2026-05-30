package com.wang.asset.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 生成记录视图对象
 */
@Data
public class GenerationRecordVO {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    private String userPrompt;
    private String finalPrompt;
    private String styleName;
    private String sizeName;
    private String typeName;
    private String typeCode;
    private Integer level;
    private String levelName;
    private Integer width;
    private Integer height;
    private String imageUrl;
    private String imageFilename;
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}