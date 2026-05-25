package com.wang.asset.mapper;

import com.wang.asset.domain.po.AssetType;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Select;

/**
 * <p>
 * 素材类型配置表 Mapper 接口
 * </p>
 *
 * @author yang
 * @since 2026-05-24
 */
public interface AssetTypeMapper extends BaseMapper<AssetType> {
    @Select("SELECT * FROM asset_type WHERE type_code = #{code} AND deleted = 0 AND status = 1")
    AssetType selectByCode(String code);
}
