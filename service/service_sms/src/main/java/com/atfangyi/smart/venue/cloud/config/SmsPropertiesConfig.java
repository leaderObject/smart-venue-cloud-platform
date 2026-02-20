package com.atfangyi.smart.venue.cloud.config;

/*
 * @Author:  方毅
 * @date:  2025/9/22 16:04
 */

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;


@ConfigurationProperties(prefix = "aliyun")
@Data
public class SmsPropertiesConfig {
    private  String  host;
    private  String  path;
    private  String  method;
    private  String  appcode;
    private  String  smsSignId;
    private  String  templateId;
}
