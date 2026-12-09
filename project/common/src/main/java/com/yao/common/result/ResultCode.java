package com.yao.common.result;
import lombok.Getter;


@Getter
public enum ResultCode {
    SUCCESS(200,"success"),
    FAIL(4001,"FAIL"),
    USER_EXISTS(4000,"用户已存在"),
    ERROR(4002,"业务繁忙"),
    PASSWORD_FAIL(4003,"密码错误"),
    UNLOGIN(4004,"未登录"),
    REQUEST_NULL(4005,"参数为空");


    public Integer code;
    public String message;

    ResultCode(Integer code, String msg) {
        this.code = code;
        this.message = msg;
    }

}
