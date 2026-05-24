package com.wang.asset.service.impl;

import com.wang.asset.domain.po.AssetType;
import com.wang.asset.mapper.AssetTypeMapper;
import com.wang.asset.service.IAssetTypeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 素材类型配置表 服务实现类
 * </p>
 *
 * @author yang
 * @since 2026-05-24
 */
@Service
public class AssetTypeServiceImpl extends ServiceImpl<AssetTypeMapper, AssetType> implements IAssetTypeService {

}
