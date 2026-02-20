package com.atfangyi.smart.venue.cloud.user.service;


import com.atfangyi.smart.venue.cloud.model.user.UserInfo;
import com.atfangyi.smart.venue.cloud.vo.user.LoginVo;
import com.atfangyi.smart.venue.cloud.vo.user.UserAuthVo;
import com.atfangyi.smart.venue.cloud.vo.user.UserInfoQueryVo;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.Map;

/**
 * <p>
 * 用户表 服务类
 * </p>
 *
 * @author 方毅
 * @since 2025-09-22 13:45:32
 */
public interface UserInfoService extends IService<UserInfo> {

    Map<String, Object> login(LoginVo loginVo);

    Map<String, Object> callback(String code, String state);

    UserInfo getUserInfo(String token);

    void saveUserAuth(UserAuthVo userAuthVo, String token);

    Map<String, Object> queryPageList(Long page, Long limit, UserInfoQueryVo userInfoQueryVo);

    Map<String, Object> showDetail(Long id);

    void approval(Long id, Integer status);

    Map<String, Object> getAuthPageList(Long page, Long limit, UserInfoQueryVo userInfoQueryVo);



}
