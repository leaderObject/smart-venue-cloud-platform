package com.atfangyi.smart.venue.cloud.user.service.impl;

/*
 * @Author:  方毅
 * @date:  2025/11/14 22:25
 */

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.IdUtil;
import com.alibaba.cloud.commons.lang.StringUtils;
import com.atfangyi.smart.venue.cloud.constant.RedisConstant;
import com.atfangyi.smart.venue.cloud.exception.ServiceException;
import com.atfangyi.smart.venue.cloud.model.user.UserLoginInfo;
import com.atfangyi.smart.venue.cloud.result.ResultEnum;
import com.atfangyi.smart.venue.cloud.user.mapper.UserLoginInfoMapper;
import com.atfangyi.smart.venue.cloud.user.service.UserLoginInfoService;
import com.atfangyi.smart.venue.cloud.util.MD5;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class UserLoginInfoServiceImpl extends ServiceImpl<UserLoginInfoMapper, UserLoginInfo> implements UserLoginInfoService {

    @Autowired
    private UserLoginInfoMapper userLoginInfoMapper;

    @Autowired
    private RedisTemplate redisTemplate;

    @Override
    @Transactional
    public Object register(UserLoginInfo userLoginInfo) {
        Assert.notNull(userLoginInfo, "提交数据不能为空");
        if (StringUtils.isBlank(userLoginInfo.getUsername()) || StringUtils.isBlank(userLoginInfo.getPassword()))
            throw new ServiceException(ResultEnum.USER_PASSWORD_NOT_NULL
            );
        if (userLoginInfoMapper.selectCount(Wrappers.lambdaQuery(UserLoginInfo.class).eq(UserLoginInfo::getUsername, userLoginInfo.getUsername())) > 0)
            if (userLoginInfoMapper.insert(userLoginInfo) < 1) throw new ServiceException(ResultEnum.REGISTER_AGAIN);
        userLoginInfo.setPassword(MD5.encrypt(userLoginInfo.getPassword()));
        if (userLoginInfoMapper.insert(userLoginInfo) < 1) throw new ServiceException(ResultEnum.FAILED);
        return "success";
    }


    public

    @Override String login(UserLoginInfo userLoginInfo) {
        Assert.notNull(userLoginInfo, "提交数据不能为空");
        if (StringUtils.isBlank(userLoginInfo.getUsername()) || StringUtils.isBlank(userLoginInfo.getPassword()))
            throw new ServiceException(ResultEnum.USER_PASSWORD_NOT_NULL);
        UserLoginInfo loginInfo = userLoginInfoMapper.selectOne(Wrappers.lambdaQuery(UserLoginInfo.class).eq(UserLoginInfo::getUsername, userLoginInfo.getUsername()));
        if (loginInfo == null) throw new ServiceException(ResultEnum.ACCOUNT_ERROR);
        if (!loginInfo.getPassword().equals(MD5.encrypt(userLoginInfo.getPassword())))
            throw new ServiceException(ResultEnum.PASSWORD_ERROR);
        /**
         * @Author 方毅
         * 验证信息成功 存入Redis  注意当前没有做redis缓存会出现的问题和数据一致性
         */
        String snowflakeNextIdStr = IdUtil.getSnowflakeNextIdStr();
        redisTemplate.opsForValue().set(RedisConstant.USER_ADMIN_LOGIN_KEY_PREFIX + snowflakeNextIdStr, loginInfo);
        return snowflakeNextIdStr;
    }

    public static void main(String[] args) {
        System.out.println(MD5.encrypt("fangyi"));
    }

}