package com.atfangyi.smart.venue.cloud;

/*
 * @Author:  方毅
 * @date:  2025/9/30 14:24
 */

import com.atfangyi.smart.venue.cloud.order.prop.WxPayProperties;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.core.env.ConfigurableEnvironment;

import javax.annotation.PostConstruct;

@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
@EnableConfigurationProperties(value = {WxPayProperties.class})
public class OrderServiceApplication {

    @Value("${spring.application.name}")
    private String serverName;

    @Value("${server.port}")
    private String serverPort;

    private static final Logger logger = LoggerFactory.getLogger(OrderServiceApplication.class);
    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
    }

    @PostConstruct
    public void logStartupMessage() {
        String accessUrl = "http://localhost:" + serverPort;
        logger.info("===============================================");
        logger.info("           订单服务启动成功！");
        logger.info("           服务名称：service-order");
        logger.info("           启动时间：{}", java.time.LocalDateTime.now());
        logger.info("           服务名称：{}", serverName);
        logger.info("           访问地址：{}", accessUrl);
        logger.info("===============================================");
    }
}
