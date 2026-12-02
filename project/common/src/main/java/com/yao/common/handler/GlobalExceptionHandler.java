package com.yao.common.handler;

import com.yao.common.exception.BusinessException;
import com.yao.common.result.Result;
import com.yao.common.result.ResultCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e) {
        return Result.error(e.getResultCode(),e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
     log.error("全局处理器处理异常:",e);
     return Result.error(ResultCode.ERROR,"业务繁忙");
    }
}
