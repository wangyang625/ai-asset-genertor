package com.wang.asset.common.result;

import lombok.Getter;

/**
 * 统一状态码枚举
 * 规范：code 使用 5 位数字
 *   - 1xxxx：系统级错误
 *   - 2xxxx：业务级错误
 *   - 200：成功
 */
@Getter
public enum ResultCode {

    // ========== 成功 ==========
    SUCCESS(200, "操作成功"),

    // ========== 客户端错误 4xx ==========
    BAD_REQUEST(400, "参数错误"),
    UNAUTHORIZED(401, "未授权"),
    FORBIDDEN(403, "禁止访问"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不允许"),
    TOO_MANY_REQUESTS(429, "请求过于频繁，请稍后重试"),

    // ========== 服务端错误 5xx ==========
    INTERNAL_ERROR(500, "服务器内部错误"),
    AI_API_ERROR(501, "AI API 调用失败"),
    IMAGE_GENERATE_ERROR(502, "图片生成失败"),
    IMAGE_SAVE_ERROR(503, "图片保存失败"),
    VECTOR_SEARCH_ERROR(504, "向量检索失败"),
    FILE_UPLOAD_ERROR(505, "文件操作失败"),

    // ========== 业务错误 2xxxx ==========
    PROMPT_EMPTY(20001, "描述内容不能为空"),
    PROMPT_TOO_LONG(20002, "描述内容过长"),
    STYLE_NOT_FOUND(20003, "风格不存在"),
    SIZE_NOT_FOUND(20004, "尺寸不存在"),
    GENERATE_BUSY(20005, "系统繁忙，生成队列已满"),
    CONTENT_VIOLATION(20006, "描述内容违规，请修改后重试"),
    TYPE_NOT_FOUND(20007,"要生成的类型不存在"),
    RECORD_NOT_FOUND(20008,"记录不存在"),
    GENERATE_ERROR(20009,"生成错误" );

    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}