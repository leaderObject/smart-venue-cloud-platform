package com.atfangyi.smart.venue.cloud;

import com.atfangyi.smart.venue.cloud.impl.ServiceCmnFeignImpl;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

/*
 * @Author:  方毅
 * @date:  2025/9/16 21:56
 */
@FeignClient(value = "service-cmn", url = "127.0.0.1:8202", fallback = ServiceCmnFeignImpl.class)
public interface ServiceCmnFeign {

    String PATH = "/admin/cmn/dict";

    @PostMapping(value = PATH + "/queryDictValue/{value}", produces = MediaType.APPLICATION_JSON_UTF8_VALUE
            , consumes = "application/json;charset=UTF-8")
    String queryDictValue(@PathVariable String value);
}
