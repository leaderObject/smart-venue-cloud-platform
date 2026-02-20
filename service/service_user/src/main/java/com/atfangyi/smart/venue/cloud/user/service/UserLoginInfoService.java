package com.atfangyi.smart.venue.cloud.user.service;


import com.atfangyi.smart.venue.cloud.model.user.UserLoginInfo;
import com.baomidou.mybatisplus.extension.service.IService;

/*
 * @Author:  方毅
 * @date:  2025/11/14 22:24
 */public interface UserLoginInfoService  extends IService<UserLoginInfo> {
    Object register(UserLoginInfo userLoginInfo);


    String login(UserLoginInfo userLoginInfo);
}
