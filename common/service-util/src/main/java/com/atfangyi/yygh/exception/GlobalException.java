package com.atfangyi.smart.venue.cloud.exception;

import com.atfangyi.smart.venue.cloud.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/*
 * @Author:  方毅
 * @date:  2025/9/5 16:04
 */
@RestControllerAdvice
@Slf4j
public class GlobalException {

    @ExceptionHandler(YyghlException.class)
    public Result result(YyghlException e) {
        log.error("出现异常{}", e.getMessage());
        Result result = new Result<>();
        result.setCode(e.getCode());
        result.setMessage(e.getMessage());
        return result;
    }

    @ExceptionHandler(ServiceException.class)
    public Result result(ServiceException e) {
        log.error("出现异常{}", e.getMessage());
        Result result = new Result<>();
        result.setCode(e.getCode());
        result.setMessage(e.getMessage());
        return result;
    }


    @ExceptionHandler(RuntimeException.class)
    public Result result(RuntimeException e) {
        log.error("出现异常{}", e.getMessage());
        e.printStackTrace();
        Result result = new Result<>();
        result.setCode(500);
        result.setMessage(e.getMessage());
        return result;
    }


    @ExceptionHandler(Exception.class)
    public Result result(Exception e) {
        log.error("出现异常{}", e.getMessage());
        e.printStackTrace();
        Result result = new Result<>();
        result.setCode(500);
        result.setMessage(e.getMessage());
        return result;
    }

}
