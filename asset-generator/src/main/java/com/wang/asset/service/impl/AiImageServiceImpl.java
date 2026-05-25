package com.wang.asset.service.impl;

import com.alibaba.dashscope.aigc.imagesynthesis.ImageSynthesis;
import com.alibaba.dashscope.aigc.imagesynthesis.ImageSynthesisParam;
import com.alibaba.dashscope.aigc.imagesynthesis.ImageSynthesisResult;

import com.alibaba.dashscope.exception.ApiException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import com.wang.asset.common.exception.BusinessException;
import com.wang.asset.common.result.ResultCode;
import com.wang.asset.config.AiConfig;
import com.wang.asset.service.AiImageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.util.Map;

/**
 * AI 图片生成 Service 实现
 * 通过阿里百炼 SDK 调用通义万相文生图模型
 *
 * 模型说明：
 *   - wanx2.1-t2i-turbo : 生成速度快，0.14元/张
 *   - wanx2.1-t2i-plus : 细节更丰富，0.20元/张
 *   - wanx2.0-t2i-turbo : 性价比高，0.04元/张
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiImageServiceImpl implements AiImageService {

    private final AiConfig aiConfig;

    @Override
    public byte[] generateImage(String prompt, int width, int height) {
        String model = "wanx2.0-t2i-turbo";
        log.info("开始调用通义万相生成图片: model={}, size={}*{}", aiConfig.getModel(), width, height);
        // 构建文生图参数
        String size = "1024*1024";

        ImageSynthesisParam param = ImageSynthesisParam.builder()
                .apiKey(aiConfig.getApiKey())
                .model(model)
                .prompt(prompt)
                .n(1)
                .size(size)
                .build();

        // 调用通义万相 API
        ImageSynthesisResult result;
        try {
            ImageSynthesis imageSynthesis = new ImageSynthesis();
            result = imageSynthesis.call(param);
        } catch (ApiException | NoApiKeyException e) {
            log.error("通义万相 API 调用失败: {}", e.getMessage(), e);
            throw new BusinessException(ResultCode.GENERATE_ERROR, "AI服务调用失败: " + e.getMessage());
        }

        // 解析返回结果
        if (result == null || result.getOutput() == null
                || result.getOutput().getResults() == null
                || result.getOutput().getResults().isEmpty()) {
            throw new BusinessException(ResultCode.GENERATE_ERROR, "AI未返回图片结果");
        }

        Map<String, String> item = result.getOutput().getResults().get(0);
        String imageUrl = item.get("url");
        log.info("图片生成成功: url={}", imageUrl);

        // 下载图片为字节数组
        return downloadImage(imageUrl);
    }

    /**
     * 从 URL 下载图片为字节数组
     */
    private byte[] downloadImage(String imageUrl) {
        try {
            URL url = URI.create(imageUrl).toURL();
            try (InputStream in = url.openStream();
                 ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                in.transferTo(out);
                return out.toByteArray();
            }
        } catch (Exception e) {
            log.error("图片下载失败: url={}, error={}", imageUrl, e.getMessage(), e);
            throw new BusinessException(ResultCode.IMAGE_SAVE_ERROR, "图片下载失败");
        }
    }
}