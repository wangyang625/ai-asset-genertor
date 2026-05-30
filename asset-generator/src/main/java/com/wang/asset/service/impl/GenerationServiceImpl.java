package com.wang.asset.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wang.asset.common.enums.AssetLevelEnum;
import com.wang.asset.common.exception.BusinessException;
import com.wang.asset.common.result.ResultCode;

import com.wang.asset.domain.dto.GenerateRequest;
import com.wang.asset.domain.po.AssetSize;
import com.wang.asset.domain.po.AssetStyle;
import com.wang.asset.domain.po.AssetType;
import com.wang.asset.domain.po.GenerationRecord;
import com.wang.asset.domain.vo.GenerationRecordVO;
import com.wang.asset.mapper.GenerationRecordMapper;
import com.wang.asset.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * 素材生成 Service 实现
 * 核心业务类：提示词拼接 → AI生成 → 图片保存 → 记录入库
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GenerationServiceImpl extends ServiceImpl<GenerationRecordMapper, GenerationRecord> implements IGenerationService {

    private final IAssetStyleService styleService;
    private final IAssetSizeService sizeService;
    private final IAssetTypeService typeService;
    private final AiImageService aiImageService;

    @Value("${app.storage.image-path}")
    private String imageBasePath;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public GenerationRecordVO generate(GenerateRequest request) {
        // 1. 参数校验
        validateRequest(request);

        // 2. 查询关联配置
        AssetStyle style = styleService.getStyleById(request.getStyleId());
        AssetSize size = sizeService.getSizeById(request.getSizeId());
        AssetType type = typeService.getTypeByCode(request.getAssetType());

        // 3. 构建完整提示词
        String finalPrompt = buildFinalPrompt(request.getPrompt(), style, type);
        log.info("最终提示词: {}", finalPrompt);

        // 4. 调用 AI 生成图片
        long startTime = System.currentTimeMillis();
        byte[] imageData = aiImageService.generateImage(finalPrompt, size.getWidth(), size.getHeight());
        int costTime = (int) (System.currentTimeMillis() - startTime);
        log.info("AI生成耗时: {}ms", costTime);

        // 5. 保存图片到本地（D盘）
        String fileName = UUID.randomUUID().toString().replace("-", "") + ".png";
        String dateDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String dirPath = imageBasePath + dateDir;
        String filePath = dirPath + "/" + fileName;

        try {
            Path dir = Path.of(dirPath);
            if (!Files.exists(dir)) {
                Files.createDirectories(dir);
            }
            Files.write(Path.of(filePath), imageData);
        } catch (Exception e) {
            log.error("图片保存失败: {}", e.getMessage(), e);
            throw new BusinessException(ResultCode.IMAGE_SAVE_ERROR, "图片保存失败");
        }

        // 6. 保存生成记录到数据库
        String imageUrl = "/images/" + dateDir + "/" + fileName;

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
        record.setAiModel("wanx2.1-t2i-turbo");
        record.setGenerationTimeMs(costTime);
        record.setStatus(true);

        save(record);
        log.info("素材生成成功: id={}, cost={}ms, path={}", record.getId(), costTime, imageUrl);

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
//TODO
    @Override
    public Resource getImageFile(Long id) {
        GenerationRecord record = getById(id);
        if (record == null || record.getDeleted() == 1) {
            throw new BusinessException(ResultCode.RECORD_NOT_FOUND);
        }
        String realPath = record.getImageUrl().replaceFirst("/images", "");
        File file = new File(imageBasePath, realPath);
        return new FileSystemResource(file);
    }

    // ========== 私有方法 ==========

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

    /**
     * 构建完整提示词
     * 格式: [类型前缀] + [用户描述] + [风格模板] + [横版朝向] + [PNG格式]
     */
    private String buildFinalPrompt(String userPrompt, AssetStyle style, AssetType type) {
        StringBuilder sb = new StringBuilder();

        // 类型前缀
        switch (type.getTypeCode()) {
            case "character": sb.append("game character sprite, "); break;
            case "ui":         sb.append("game UI element, "); break;
            case "item":       sb.append("game item prop, "); break;
            default:           sb.append("game asset, ");
        }

        // 用户描述
        sb.append(userPrompt);

        // 风格模板
        if (style.getStylePrompt() != null && !style.getStylePrompt().isBlank()) {
            sb.append(", ").append(style.getStylePrompt());
        }

        // 横版朝向 + PNG格式
        sb.append(", side-scrolling perspective, facing right, ");
        sb.append("PNG format, transparent background, game asset");

        return sb.toString();
    }

    private GenerationRecordVO convertToVO(GenerationRecord record) {
        return convertToVO(record, null, null, null);
    }

    private GenerationRecordVO convertToVO(GenerationRecord record,
                                           AssetStyle style,
                                           AssetSize size,
                                           AssetType type) {
        GenerationRecordVO vo = new GenerationRecordVO();
        BeanUtils.copyProperties(record, vo);

        if (style != null) {
            vo.setStyleName(style.getStyleName());
        }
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