package com.atfangyi.smart.venue.cloud.aspect;

import com.atfangyi.smart.venue.cloud.annotation.AdminLogin;
import com.atfangyi.smart.venue.cloud.constant.RedisConstant;
import com.atfangyi.smart.venue.cloud.exception.ServiceException;
import com.atfangyi.smart.venue.cloud.model.user.UserLoginInfo;
import com.atfangyi.smart.venue.cloud.result.ResultEnum;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/*
 * @Author:  方毅
 * @date:  2025/11/14 22:59
 */
@Slf4j
@Aspect
@Component
public class AdminLoginAspect {


    @Autowired
    private RedisTemplate redisTemplate;


    @Around(value = "@annotation(adminLogin)")
    public Object adminLogin(ProceedingJoinPoint joinPoint, AdminLogin adminLogin) {
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        ServletRequestAttributes servletRequestAttributes = (ServletRequestAttributes) requestAttributes;
        String token = servletRequestAttributes.getRequest().getHeader("token");
        UserLoginInfo loginInfo = (UserLoginInfo) redisTemplate.opsForValue().get(RedisConstant.USER_ADMIN_LOGIN_KEY_PREFIX + token);
        if (loginInfo == null) {
            log.error("用户未登录");
            throw new ServiceException(ResultEnum.LOGIN_AUTH);
        }
        try {
            return joinPoint.proceed();
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }
}
