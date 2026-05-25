package com.wang.asset.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wang.asset.common.constant.AssetConstant;
import com.wang.asset.common.constant.RedisConstant;
import com.wang.asset.common.enums.AssetLevelEnum;
import com.wang.asset.common.enums.AssetTypeEnum;
import com.wang.asset.common.exception.BusinessException;
import com.wang.asset.common.result.PageResult;
import com.wang.asset.common.result.ResultCode;
import com.wang.asset.common.util.FileUtil;
import com.wang.asset.common.util.PromptUtil;
import com.wang.asset.domain.dto.GenerateRequest;
import com.wang.asset.domain.dto.RecordResponse;
import com.wang.asset.domain.po.AssetSize;
import com.wang.asset.domain.po.AssetStyle;
import com.wang.asset.domain.po.AssetType;
import com.wang.asset.domain.po.GenerationRecord;
import com.wang.asset.domain.vo.GenerationRecordVO;
import com.wang.asset.mapper.GenerationRecordMapper;
import com.wang.asset.service.IAssetSizeService;
import com.wang.asset.service.IAssetStyleService;
import com.wang.asset.service.IAssetTypeService;
import com.wang.asset.service.IGenerationService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 /**
 * 素材生成 Service 实现
 *
 * @author yang
 * @since 2026-05-24
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GenerationServiceImpl extends ServiceImpl<GenerationRecordMapper, GenerationRecord> implements IGenerationService {

    private final IAssetStyleService styleService;
    private final IAssetSizeService sizeService;
    private final IAssetTypeService typeService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public GenerationRecordVO generate(GenerateRequest request) {
        validateRequest(request);

        AssetStyle style = styleService.getStyleById(request.getStyleId());
        AssetSize size = sizeService.getSizeById(request.getSizeId());
        AssetType type = typeService.getTypeByCode(request.getAssetType());

        String finalPrompt = buildFinalPrompt(request.getPrompt(), style, type);
        String fileName = UUID.randomUUID().toString().replace("-", "") + ".png";
        String imageUrl = "/images/" + fileName;

        GenerationRecord record = new GenerationRecord();
        record.setUserPrompt(request.getPrompt());
        record.setFinalPrompt(finalPrompt);
        record.setStyleId(style.getId());
        record.setSizeId(size.getId());
        record.setTypeId(type.getId());
        record.setLevel(request.getLevel());
        record.setImageUrl(imageUrl);
        record.setImageFilename(fileName);
        record.setImageWidth(size.getWidth());
        record.setImageHeight(size.getHeight());
        record.setAiModel("tongyi-wanxiang");
        record.setStatus(true);

        save(record);
        log.info("素材生成成功: id={}", record.getId());

        return convertToVO(record, style, size, type);
    }

    @Override
    public IPage<GenerationRecordVO> listRecords(Long pageNum, Long pageSize) {
        Page<GenerationRecord> page = new Page<>(pageNum, pageSize);
        IPage<GenerationRecord> recordPage = lambdaQuery()
                .eq(GenerationRecord::getDeleted, 0)
                .orderByDesc(GenerationRecord::getCreateTime)
                .page(page);
        return recordPage.convert(this::convertToVO);
    }

    @Override
    public GenerationRecordVO getRecordDetail(Long id) {
        GenerationRecord record = getById(id);
        if (record == null || record.getDeleted() == 1) {
            throw new BusinessException(ResultCode.RECORD_NOT_FOUND);
        }
        AssetStyle style = styleService.getById(record.getStyleId());
        AssetSize size = sizeService.getById(record.getSizeId());
        AssetType type = typeService.getById(record.getTypeId());
        return convertToVO(record, style, size, type);
    }

    private void validateRequest(GenerateRequest request) {
        if (request.getPrompt() == null || request.getPrompt().trim().isEmpty()) {
            throw new BusinessException(ResultCode.PROMPT_EMPTY);
        }
        if (request.getPrompt().length() > 200) {
            throw new BusinessException(ResultCode.PROMPT_TOO_LONG);
        }
        if (request.getLevel() == null || request.getLevel() < 1 || request.getLevel() > 5) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "等级必须在1-5之间");
        }
    }

    private String buildFinalPrompt(String userPrompt, AssetStyle style, AssetType type) {
        StringBuilder sb = new StringBuilder();
        switch (type.getTypeCode()) {
            case "character": sb.append("game character sprite, "); break;
            case "ui": sb.append("game UI element, "); break;
            case "item": sb.append("game item prop, "); break;
            default: sb.append("game asset, ");
        }
        sb.append(userPrompt);
        if (style.getStylePrompt() != null) {
            sb.append(", ").append(style.getStylePrompt());
        }
        sb.append(", side-scrolling perspective, facing right, PNG format, transparent background, game asset");
        return sb.toString();
    }

    private GenerationRecordVO convertToVO(GenerationRecord record) {
        return convertToVO(record, null, null, null);
    }

    private GenerationRecordVO convertToVO(GenerationRecord record, AssetStyle style, AssetSize size, AssetType type) {
        GenerationRecordVO vo = new GenerationRecordVO();
        BeanUtils.copyProperties(record, vo);
        if (style != null) vo.setStyleName(style.getStyleName());
        if (size != null) {
            vo.setSizeName(size.getSizeName());
            vo.setWidth(size.getWidth());
            vo.setHeight(size.getHeight());
        }
        if (type != null) {
            vo.setTypeName(type.getTypeName());
            vo.setTypeCode(type.getTypeCode());
        }
        vo.setLevelName(AssetLevelEnum.fromLevel(record.getLevel()).getName());
        return vo;
    }
}
