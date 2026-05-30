package com.wang.asset.domain.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import java.io.Serializable;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 生成记录表
 * </p>
 *
 * @author yang
 * @since 2026-05-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("generation_record")
public class GenerationRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 记录ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 用户输入的原始描述
     */
    private String userPrompt;

    /**
     * 拼接后的完整提示词（含风格模板）
     */
    private String finalPrompt;

    /**
     * 关联风格ID
     */
    private Long styleId;

    /**
     * 关联尺寸ID
     */
    private Long sizeId;

    /**
     * 关联素材类型ID
     */
    private Long typeId;

    /**
     * 素材等级：1-5
     */
    private Integer level;

    /**
     * 生成图片存储路径/URL
     */
    private String imageUrl;

    /**
     * 图片文件名
     */
    private String imageFilename;

    /**
     * 图片文件大小（字节）
     */
    private Integer imageSizeBytes;

    /**
     * 实际生成图片宽度
     */
    private Integer imageWidth;

    /**
     * 实际生成图片高度
     */
    private Integer imageHeight;

    /**
     * 图片格式：png
     */
    private String imageFormat;

    /**
     * 使用的AI模型
     */
    private String aiModel;

    /**
     * 生成耗时（毫秒）
     */
    private Integer generationTimeMs;

    /**
     * 状态：0-生成失败，1-生成成功，2-处理中
     */
    private Boolean status;

    /**
     * 错误信息（生成失败时记录）
     */
    private String errorMessage;

    /**
     * 缓存键（MD5(user_prompt+style_id+size_id+level)）
     */
    private String cacheKey;

    /**
     * 是否来自缓存：0-否，1-是
     */
    private Boolean isCached;

    /**
     * 生成时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 是否来自缓存：0-否，1-是
     */
    private Integer deleted;

}
