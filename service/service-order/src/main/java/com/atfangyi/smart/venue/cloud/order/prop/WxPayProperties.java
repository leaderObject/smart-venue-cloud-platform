package com.atfangyi.smart.venue.cloud.order.prop;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/*
 * @Author:  方毅
 * @date:  2025/10/6 14:34
 */
@ConfigurationProperties(prefix = "weixin.pay")
@Data
public class WxPayProperties {

    private String appid;

    private String partner;

    private String partnerkey;
}
