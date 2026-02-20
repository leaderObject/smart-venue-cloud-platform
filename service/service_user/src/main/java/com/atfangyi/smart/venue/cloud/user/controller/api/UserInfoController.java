package com.atfangyi.smart.venue.cloud.user.controller.api;

import com.atfangyi.smart.venue.cloud.result.R;
import com.atfangyi.smart.venue.cloud.result.Result;
import com.atfangyi.smart.venue.cloud.user.config.WxLoginParameters;
import com.atfangyi.smart.venue.cloud.user.service.UserInfoService;
import com.atfangyi.smart.venue.cloud.vo.user.LoginVo;
import com.atfangyi.smart.venue.cloud.vo.user.UserAuthVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;

/**
 * <p>
 * 用户表 前端控制器
 * </p>
 *
 * @author 方毅
 * @since 2025-09-22 13:45:32
 */
@Controller
@RequestMapping("/user/user-info")
@Api(tags = "用户模块")
public class UserInfoController {

    @Autowired
    private UserInfoService userInfoService;

    @Autowired
    private WxLoginParameters wxLoginParameters;


    @ApiOperation("用户手机号登录接口")
    @PostMapping("/login")
    @ResponseBody
    public R login(@RequestBody LoginVo loginVo) {
        /**
         * 返回的数据为用户的姓名(name,NickName,phone) 和 token
         */
        return R.ok("data", userInfoService.login(loginVo));
    }

    @ApiOperation("获取微信对接参数")
    @GetMapping("/WxParameters")
    @ResponseBody
    public R WxParameters() {
        HashMap<String, Object> map = new HashMap<>();
        map.put("appid", wxLoginParameters.getAppId());
        map.put("redirectUri", wxLoginParameters.getRedirect());
        map.put("scope", "snsapi_login");
        return R.ok("data", map);
    }

    //user/user-info/wx/callback
    @ApiOperation("微信登录成功后回调接口")
    @GetMapping("/wx/callback")
    public String callback(@RequestParam("code") String code, @RequestParam("state") String state) {
        Map<String, Object> map = userInfoService.callback(code, state);
        try {
            return "redirect:http://localhost:3000/weixin/callback?token="
                    + map.get("token") + "&openid=" + map.get("openid") + "&name=" + URLEncoder.encode(map.get("name").toString(), "utf-8");
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        }
    }


    @ApiOperation("获取用户信息")
    @GetMapping("/getUserInfo")
    @ResponseBody
    public R getUserInfo(@RequestHeader("token") String token) {
        return R.ok("data", userInfoService.getUserInfo(token));
    }

    @ApiOperation("保存用户身份认证信息")
    @PostMapping("/saveUserAuth")
    @ResponseBody
    public Result saveUserAuth(@RequestBody UserAuthVo userAuthVo, @RequestHeader("token") String token) {
        userInfoService.saveUserAuth(userAuthVo, token);
        return Result.ok();
    }



}
