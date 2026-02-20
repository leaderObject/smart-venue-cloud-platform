package com.atfangyi.smart.venue.cloud.user.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/*
 * @Author:  方毅
 * @date:  2025/9/24 10:38
 */
@Component
@ConfigurationProperties(prefix = "wx.login")
@Data
public class WxLoginParameters {

    private String appId;

    private String appSecret;

    private String redirect;

}
