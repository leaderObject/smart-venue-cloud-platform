package com.atfangyi.smart.venue.cloud.exception;

/*
 * @Author:  方毅
 * @date:  2025/9/5 15:58
 */

import com.atfangyi.smart.venue.cloud.result.ResultEnum;
import lombok.Data;

@Data
public class YyghlException extends RuntimeException {
    private Integer code;

    private String message;

    public YyghlException(ResultEnum resultEnum) {
        this.code = resultEnum.getCode();
        this.message = resultEnum.getMessage();
    }

    public YyghlException(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public YyghlException(String message) {
        this.code = 500;
        this.message = message;
    }
}
