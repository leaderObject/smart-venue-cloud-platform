package com.atfangyi.smart.venue.cloud.controller;

import com.atfangyi.smart.venue.cloud.result.R;
import com.atfangyi.smart.venue.cloud.result.Result;
import com.atfangyi.smart.venue.cloud.service.SmsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/*
 * @Author:  方毅
 * @date:  2025/9/22 15:53
 */
@RestController
@RequestMapping("/sms")
@Api(tags = "短信模块")
public class SmsController {

    @Autowired
    private SmsService smsService;

    @ApiOperation("发送短信接口")
    @GetMapping("/sendMessageCode/{phone}")
    public Result sendMessageCode(@PathVariable String phone) {
        return smsService.sendMessageCode(phone) ? Result.ok() : Result.fail();
    }
}
