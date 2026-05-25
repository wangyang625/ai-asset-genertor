package com.wang.asset.service;

/**
 * AI 图片生成 Service 接口
 * 调用通义万相 API 生成图片
 */
public interface AiImageService {

    /**
     * 根据提示词生成图片
     *
     * @param prompt 完整提示词
     * @param width  图片宽度
     * @param height 图片高度
     * @return 图片字节数组（PNG格式）
     */
    byte[] generateImage(String prompt, int width, int height);
}