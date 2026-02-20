package com.atfangyi.smart.venue.cloud;

import com.atfangyi.smart.venue.cloud.impl.ServiceUserFeignImpl;
import com.atfangyi.smart.venue.cloud.model.user.Patient;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/*
 * @Author:  方毅
 * @date:  2025/9/16 21:56
 */
@FeignClient(value = "service-user", url = "127.0.0.1:8160", fallback = ServiceUserFeignImpl.class)
public interface ServiceUserFeign {


    String PATH = "/user/patient";

    @GetMapping(PATH + "/queryPatientById/{Id}")
    Patient patient(@PathVariable Long Id);
}
