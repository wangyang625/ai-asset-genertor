package com.wang.asset.common.exception;

import com.wang.asset.common.result.ResultCode;
import lombok.Getter;

import java.io.Serial;

/**
 * 自定义业务异常
 * 在 Service 层业务逻辑中主动抛出
 * 由 GlobalExceptionHandler 统一捕获处理

 * 使用示例：
 *   throw new BusinessException(ResultCode.PROMPT_EMPTY);
 *   throw new BusinessException(ResultCode.STYLE_NOT_FOUND);
 *   throw new BusinessException(20010, "自定义错误消息");
 */
@Getter
public class BusinessException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 错误码 */
    private final int code;

    /** 错误消息 */
    private final String message;

    /**
     * 使用 ResultCode 构造
     */
    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
        this.message = resultCode.getMessage();
    }

    /**
     * 使用 ResultCode + 自定义消息
     */
    public BusinessException(ResultCode resultCode, String customMessage) {
        super(customMessage);
        this.code = resultCode.getCode();
        this.message = customMessage;
    }

    /**
     * 自定义 code + message
     */
    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }
}