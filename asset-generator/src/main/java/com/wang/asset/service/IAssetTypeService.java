package com.wang.asset.service;

import com.wang.asset.domain.po.AssetType;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 素材类型配置表 服务类
 * </p>
 *
 * @author yang
 * @since 2026-05-24
 */
public interface IAssetTypeService extends IService<AssetType> {
    List<AssetType> listActiveTypes();

    AssetType getTypeByCode(String code);

    AssetType getTypeById(Long id);
}
