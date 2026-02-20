package com.atfangyi.smart.venue.cloud.user.controller.admin;

/*
 * @Author:  方毅
 * @date:  2025/9/27 15:10
 */

import com.atfangyi.smart.venue.cloud.model.user.UserInfo;
import com.atfangyi.smart.venue.cloud.result.Result;
import com.atfangyi.smart.venue.cloud.user.service.UserInfoService;
import com.atfangyi.smart.venue.cloud.vo.user.UserInfoQueryVo;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/admin/user/user-info")
public class AdminUserInfoController {

    @Autowired
    private UserInfoService userInfoService;

    @PostMapping("/getPageList/{page}/{limit}")
    @ApiOperation("查询用户信息")
    public Result<Map<String, Object>> getPageList(@PathVariable Long page, @PathVariable Long limit, @RequestBody(required = false) UserInfoQueryVo userInfoQueryVo) {
        return Result.ok(userInfoService.queryPageList(page, limit, userInfoQueryVo));
    }


    @PostMapping("/getAuthPageList/{page}/{limit}")
    @ApiOperation("查询用户信息")
    public Result<Map<String, Object>> getAuthPageList(@PathVariable Long page, @PathVariable Long limit, @RequestBody(required = false) UserInfoQueryVo userInfoQueryVo) {
        return Result.ok(userInfoService.getAuthPageList(page, limit, userInfoQueryVo));
    }

    @PostMapping("/lockOrUnlock/{id}/{status}")
    @ApiOperation("锁定与解锁用户")
    public Result lockOrUnlock(@PathVariable Long id, @PathVariable Integer status) {
        LambdaUpdateWrapper<UserInfo> userInfoLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        userInfoLambdaUpdateWrapper.set(UserInfo::getStatus, status);
        userInfoLambdaUpdateWrapper.eq(UserInfo::getId, id);
        return userInfoService.update(userInfoLambdaUpdateWrapper) ? Result.ok() : Result.fail();

    }

    @PostMapping("/showDetail/{id}")
    @ApiOperation("查看用户详细信息")
    public Result<Map<String, Object>> showDetail(@PathVariable Long id) {
        return Result.ok(userInfoService.showDetail(id));
    }

    @PostMapping("/approval/{id}/{status}")
    @ApiOperation("更改用户身份认证状态")
    public Result approval(@PathVariable Long id, @PathVariable Integer status) {
        userInfoService.approval(id,status);
        return  Result.ok();
    }


}
