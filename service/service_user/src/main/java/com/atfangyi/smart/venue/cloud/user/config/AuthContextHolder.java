package com.atfangyi.smart.venue.cloud.user.config;

/*
 * @Author:  方毅
 * @date:  2025/9/25 18:26
 */

import com.atfangyi.smart.venue.cloud.util.AuthContextHolderEnum;

public class AuthContextHolder {
    public static AuthContextHolderEnum authContextHolderEnum(Integer code) {
        AuthContextHolderEnum authContextHolderEnum = AuthContextHolderEnum.NOT_AUTH;
        switch (code) {
            case 1:
                authContextHolderEnum = AuthContextHolderEnum.AUTHING;
                break;
            case 2:
                authContextHolderEnum = AuthContextHolderEnum.AUTH_SUCCESS;
                break;
            case 3:
                authContextHolderEnum = AuthContextHolderEnum.AUTH_FAILED;
                break;
            case -1:
                authContextHolderEnum = AuthContextHolderEnum.AUTH_FAILED;
        }
        return authContextHolderEnum;
    }

}
