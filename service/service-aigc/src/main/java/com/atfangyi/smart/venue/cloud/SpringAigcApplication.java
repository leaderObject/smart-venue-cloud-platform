package com.atfangyi.smart.venue.cloud;

import com.atfangyi.smart.venue.cloud.app.HospitalAigcApp;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.joda.time.DateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;


/**
 * @Author fang yi
 * @Description // TODO
 * @Date 2026/1/8 16:05
 * @Version 1.0
 */
@SuppressWarnings({"all"})
@SpringBootApplication
@RestController
@CrossOrigin
public class SpringAigcApplication {


    @Resource
    private HospitalAigcApp hospitalAigcApp;

    @GetMapping("/user/ai/chat")
    public Flux<ServerSentEvent<String>> caht(String userQuestion) {
        return hospitalAigcApp.chat(userQuestion)
                .map(chunk -> ServerSentEvent.<String>builder()
                        .data(chunk).build());
    }

    @GetMapping("/user/ai/chat/stop")
    public void caht() {
        hospitalAigcApp.stop();
    }


    protected Logger logger = LoggerFactory.getLogger(SpringAigcApplication.class);

    @Value("${server.port}")
    private String serverPort;

    @Value("${spring.application.name}")
    private String serverName;

    @Value("${spring.application.version}")
    private String version;

    public static void main(String[] args) {
        SpringApplication.run(SpringAigcApplication.class, args);
    }

    @PostConstruct
    public void logStartupMessage() {
        String accessUrl = "http://localhost:" + serverPort;
        logger.info("===============================================");
        logger.info("           智能体服务启动成功！");
        logger.info("           服务名称：service-order");
        logger.info("           启动时间：{}", DateTime.now().toString("yyyy-MM-dd HH:mm:ss"));
        logger.info("           服务名称：{}", serverName);
        logger.info("           访问地址：{}", accessUrl);
        logger.info("           版本迭代：{}", version);
        logger.info("===============================================");

    }

}
