package com.atfangyi.smart.venue.cloud.exception;

/*
 * @Author:  方毅
 * @date:  2025/11/14 23:19
 */

import com.atfangyi.smart.venue.cloud.result.ResultEnum;
import lombok.Data;

@Data
public class ServiceException  extends  RuntimeException{

    private Integer code;

    private String message;

    public ServiceException(ResultEnum resultEnum) {
        this.code = resultEnum.getCode();
        this.message = resultEnum.getMessage();
    }

    public ServiceException(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public ServiceException(String message) {
        this.code = 500;
        this.message = message;
    }

}
