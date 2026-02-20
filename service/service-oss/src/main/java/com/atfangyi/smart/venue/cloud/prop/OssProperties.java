package com.atfangyi.smart.venue.cloud.prop;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/*
 * @Author:  方毅
 * @date:  2025/9/25 15:48
 */
@ConfigurationProperties(prefix = "aliyun.oss")
@Data
public class OssProperties {
    private   String endpoint;

    private String bucketName;


}
