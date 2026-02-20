package com.atfangyi.smart.venue.cloud;

/*
 * @Author:  方毅
 * @date:  2025/9/22 13:26
 */

import com.atfangyi.smart.venue.cloud.constant.RedisConstant;
import com.atfangyi.smart.venue.cloud.model.user.UserLoginInfo;
import com.atfangyi.smart.venue.cloud.result.Result;
import com.atfangyi.smart.venue.cloud.user.config.WxLoginParameters;
import com.atfangyi.smart.venue.cloud.user.service.UserLoginInfoService;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;

@SpringBootApplication
@EnableFeignClients
@EnableDiscoveryClient
@EnableConfigurationProperties(value = WxLoginParameters.class)
@RestController
@RequestMapping("/admin/user/vue-admin-template")
public class ServiceUserApplication {
    @Autowired
    private UserLoginInfoService userLoginInfoService;

    @Autowired
    private RedisTemplate redisTemplate;

    public static void main(String[] args) {
        SpringApplication.run(ServiceUserApplication.class, args);
    }

    /**
     * 测试登录接口
     * @return
     */

    @ApiOperation(value = "注册接口")
    @PostMapping("/register")
    public Result result(@RequestBody UserLoginInfo userLoginInfo) {
        return Result.ok(userLoginInfoService.register(userLoginInfo));
    }


    @ApiOperation(value = "登录接口")
    @PostMapping("/login")
    public Result login(@RequestBody UserLoginInfo userLoginInfo) {
        return Result.ok().data(userLoginInfoService.login(userLoginInfo));
    }


    @GetMapping("/info")
    public Result info(@RequestParam String token) {
        Result result = new Result<>();
        result.setCode(200);
        HashMap map = new HashMap<>();
        map.put("roles", "admin");
        map.put("introduction", "I am FangYi");
        map.put("avatar", "https://wpimg.wallstcn.com/f778738c-e4f8-4870-b634-56703b4acafe.gif");
        map.put("introduction", "Super Admin FangYi");
        result.setData(map);
        return result;
    }

    @PostMapping("/logout")
    public Result logout(@RequestHeader String token) {
        redisTemplate.delete(RedisConstant.USER_ADMIN_LOGIN_KEY_PREFIX + token);
        return Result.ok();
    }

}
