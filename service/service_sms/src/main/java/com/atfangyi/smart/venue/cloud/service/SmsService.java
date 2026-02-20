package com.atfangyi.smart.venue.cloud.service;

import com.atfangyi.smart.venue.cloud.vo.msm.MsmVo;
import org.joda.time.DateTime;

/*
 * @Author:  方毅
 * @date:  2025/9/22 15:54
 */public interface SmsService  {

    boolean sendMessageCode(String phone);

    void SendConsumer(MsmVo msmVo);



}
