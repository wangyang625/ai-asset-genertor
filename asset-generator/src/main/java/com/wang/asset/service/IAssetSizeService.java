package com.wang.asset.service;

import com.wang.asset.domain.po.AssetSize;
import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * <p>
 * 尺寸配置表 服务类
 * </p>
 *
 * @author yang
 * @since 2026-05-24
 */
public interface IAssetSizeService extends IService<AssetSize> {

    List<AssetSize> listActiveSizes();

    AssetSize getSizeById(Long id);
}
