package com.yao.common.exception;

import com.yao.common.result.ResultCode;
import lombok.Data;

@Data
public class BusinessException extends RuntimeException {
    private final ResultCode resultCode;

    public BusinessException(ResultCode resultCode, String message) {
        super(message);
        this.resultCode = resultCode;
    }
}
