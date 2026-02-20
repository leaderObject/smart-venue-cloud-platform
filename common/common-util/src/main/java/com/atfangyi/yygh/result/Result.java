package com.atfangyi.smart.venue.cloud.result;

/*
 * @Author:  方毅
 * @date:  2025/9/4 18:31
 */

import lombok.Data;

@Data
public class Result<T> {
    //状态码
    private Integer code;
    //响应信息
    private String message;
    //数据
    private T data;


    public static <T> Result<T> ok(T data) {
        Result<T> result = new Result<>();
        result.setCode(ResultEnum.SUCCESS.getCode());
        result.setMessage(ResultEnum.SUCCESS.getMessage());
        result.setData(data);
        return result;
    }

    public static <T> Result<T> ok() {
        Result<T> result = new Result<>();
        result.setCode(ResultEnum.SUCCESS.getCode());
        result.setMessage(ResultEnum.SUCCESS.getMessage());
        return result;
    }


    public static <T> Result<T> fail() {
        Result<T> result = new Result<>();
        result.setCode(ResultEnum.FAILED.getCode());
        result.setMessage(ResultEnum.FAILED.getMessage());
        return result;
    }

    public <T> Result<T> data(T data) {
        Result<T> result = new Result<>();
        result.setCode(this.code);
        result.setMessage(this.message);
        result.setData(data);
        return result;
    }


}

