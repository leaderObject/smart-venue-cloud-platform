package com.atfangyi.smart.venue.cloud.util;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/*
 * @Author:  方毅
 * @date:  2025/9/25 18:23
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum AuthContextHolderEnum {

    NOT_AUTH("未认证"),
    AUTHING("认证中"),
    AUTH_SUCCESS("认证成功"),
    AUTH_FAILED("认证失败");


    private String status;

}
