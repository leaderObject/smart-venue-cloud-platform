package com.atfangyi.smart.venue.cloud;

import com.atfangyi.smart.venue.cloud.result.Result;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;

/*
 * @Author:  方毅
 * @date:  2025/9/3 21:48
 */
@SpringBootApplication
@RestController
@RequestMapping("/admin/user/vue-admin-template")
@EnableFeignClients
public class ServiceHospApplication {
    public static void main(String[] args) {
        SpringApplication.run(ServiceHospApplication.class, args);
    }


}
