package com.wang.asset.controller;


import com.wang.asset.common.result.Result;
import com.wang.asset.domain.po.AssetSize;
import com.wang.asset.domain.po.AssetStyle;
import com.wang.asset.domain.po.AssetType;
import com.wang.asset.service.IAssetSizeService;
import com.wang.asset.service.IAssetStyleService;
import com.wang.asset.service.IAssetTypeService;
import com.wang.asset.service.IGenerationService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * <p>
 * 尺寸配置表 前端控制器
 * </p>
 *
 * @author yang
 * @since 2026-05-24
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AssetConfigController {
    private final IAssetStyleService styleService;
    private final IAssetSizeService sizeService;
    private final IAssetTypeService typeService;
    private final IGenerationService generationService;


    /**
     * 获取风格列表
     * GET /api/config/styles
     */
    @GetMapping("/style/list")
    public Result<List<AssetStyle>> listStyles() {
        return Result.success(styleService.listActiveStyles());
    }

//    /**
//     * 获取尺寸列表
//     * GET /api/config/sizes
//     */
//    @GetMapping("/size/list")
//    public Result<List<AssetSize>> listSizes() {
//        return Result.success(sizeService.listActiveSizes());
//    }

    /**
     * 获取类型列表
     * GET /api/config/types
     */
    @GetMapping("/type/list")
    public Result<List<AssetType>> listTypes() {
        return Result.success(typeService.listActiveTypes());
    }

    @GetMapping("/download/{id}")
    public Resource download(@PathVariable Long id) {
        return generationService.getImageFile(id);
    }

}
