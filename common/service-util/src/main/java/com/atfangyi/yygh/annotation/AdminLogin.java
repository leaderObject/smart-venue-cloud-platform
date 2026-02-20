package com.atfangyi.smart.venue.cloud.annotation;

import org.springframework.stereotype.Indexed;

import java.lang.annotation.*;

/*
 * @Author:  方毅
 * @date:  2025/11/14 22:58
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Indexed
public @interface AdminLogin {
}
