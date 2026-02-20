package com.atfangyi.smart.venue.cloud.result;

import lombok.Getter;

/*
 * @Author:  方毅
 * @date:  2025/9/4 18:33
 */
@Getter

public enum ResultEnum {
    SUCCESS(200, "成功"),
    FAILED(500, "失败"),
    DATA_FAILED(501, "数据出现异常"),
    ACCOUNT_ERROR(214, "账号不正确"),
    PASSWORD_ERROR(215, "密码不正确"),
    REGISTER_AGAIN(301, "重复注册"),
    USER_PASSWORD_NOT_NULL(501, "账号或密码允许为空"),
    LOGIN_AUTH(401, "未登陆");
    private Integer code;
    private String message;

    ResultEnum( Integer code,String message) {
        this.code = code;
        this.message = message;
    }
}
