package com.atfangyi.smart.venue.cloud.user.admin;

/*
 * @Author:  方毅
 * @date:  2025/11/14 22:13
 */


import com.atfangyi.smart.venue.cloud.model.user.UserLoginInfo;
import com.atfangyi.smart.venue.cloud.result.Result;
import com.atfangyi.smart.venue.cloud.user.service.UserLoginInfoService;
import io.swagger.annotations.Api;

import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/user")
@Api(tags = "管理员登录模块")
public class AdminUserController {

    @Autowired
    private UserLoginInfoService userLoginInfoService;


    @ApiOperation(value = "注册接口")
    @PostMapping("/register")
    public com.atfangyi.smart.venue.cloud.result.Result result(@RequestBody UserLoginInfo userLoginInfo) {
        return Result.ok(userLoginInfoService.register(userLoginInfo));
    }

    @ApiOperation( value= "登录接口")
    @PostMapping("/login")
    public Result login(@RequestBody UserLoginInfo userLoginInfo) {
        return Result.ok(userLoginInfoService.login(userLoginInfo));
    }
}
