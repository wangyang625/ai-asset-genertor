package com.wang.asset.service;

import com.wang.asset.domain.po.AssetStyle;
import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * <p>
 * 风格配置表 服务类
 * </p>
 *
 * @author yang
 * @since 2026-05-24
 */
public interface IAssetStyleService extends IService<AssetStyle> {

    List<AssetStyle> listActiveStyles();

    AssetStyle getStyleById(Long id);
}
