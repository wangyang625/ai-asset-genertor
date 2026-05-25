package com.wang.asset.domain.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 尺寸配置表
 * </p>
 *
 * @author yang
 * @since 2026-05-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("asset_size")
public class AssetSize implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 尺寸ID，主键自增
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 尺寸名称，如：图标、角色、背景
     */
    private String sizeName;

    /**
     * 尺寸编码，用于程序识别，如：icon、character、background
     */
    private String sizeCode;

    /**
     * 宽度（像素），范围：32-2048
     */
    private Integer width;

    /**
     * 高度（像素），范围：32-2048
     */
    private Integer height;

    /**
     * 尺寸描述，用于前端展示说明
     */
    private String sizeDescription;

    /**
     * 是否默认尺寸：0-否，1-是
     */
    private Boolean isDefault;

    /**
     * 排序顺序，数字越小越靠前
     */
    private Integer sortOrder;

    /**
     * 状态：0-禁用，1-启用
     */
    private Boolean status;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 更新人
     */
    private String updateBy;

    /**
     * 扩展字段，存储额外配置（JSON格式）
     */
    private String extJson;

    /**
     * 扩展字段，存储额外配置（JSON格式）
     */
    private Integer deleted;

}
