package com.atfangyi.smart.venue.cloud.service.impl;

/*
 * @Author:  方毅
 * @date:  2025/9/22 15:54
 */

import com.atfangyi.smart.venue.cloud.config.SmsPropertiesConfig;
import com.atfangyi.smart.venue.cloud.constant.RedisConstant;
import com.atfangyi.smart.venue.cloud.exception.YyghlException;
import com.atfangyi.smart.venue.cloud.service.SmsService;
import com.atfangyi.smart.venue.cloud.utils.HttpUtils;
import com.atfangyi.smart.venue.cloud.utils.RandomUtil;
import com.atfangyi.smart.venue.cloud.vo.msm.MsmVo;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpResponse;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class SmsServiceImpl implements SmsService {

    @Autowired
    private RedisTemplate<String, String> redisTemplate;


    @Autowired
    private SmsPropertiesConfig smsPropertiesConfig;

    @Override
    public boolean sendMessageCode(String phone) {
        if (!StringUtils.isEmpty(redisTemplate.opsForValue().get(RedisConstant.REDIS_CONSTANT + phone))) {
            throw new YyghlException(500, "重复发送验证码");
        }
        Map<String, String> headers = new HashMap<String, String>();
        //最后在header中的格式(中间是英文空格)为Authorization:APPCODE 83359fd73fe94948385f570e3c139105
        headers.put("Authorization", "APPCODE " + smsPropertiesConfig.getAppcode());
        Map<String, String> querys = new HashMap<String, String>();
        String sixBitRandom = RandomUtil.getSixBitRandom();
        querys.put("mobile", phone);
        querys.put("param", "**code**:" + sixBitRandom + ",**minute**:5");
        redisTemplate.opsForValue().set(RedisConstant.REDIS_CONSTANT + phone, sixBitRandom, 5L, TimeUnit.MINUTES);
//smsSignId（短信前缀）和templateId（短信模板），可登录国阳云控制台自助申请。参考文档：http://help.guoyangyun.com/Problem/Qm.html

        querys.put("smsSignId", smsPropertiesConfig.getSmsSignId());
        querys.put("templateId", smsPropertiesConfig.getTemplateId());
        Map<String, String> bodys = new HashMap<String, String>();

        try {
            /**
             * 重要提示如下:
             * HttpUtils请从\r\n\t    \t* https://github.com/aliyun/api-gateway-demo-sign-java/blob/master/src/main/java/com/aliyun/api/gateway/demo/util/HttpUtils.java\r\n\t    \t* 下载
             *
             * 相应的依赖请参照
             * https://github.com/aliyun/api-gateway-demo-sign-java/blob/master/pom.xml
             */
            HttpResponse response = HttpUtils.doPost(smsPropertiesConfig.getHost(),
                    smsPropertiesConfig.getPath(), smsPropertiesConfig.getMethod(), headers, querys, bodys);
            System.out.println(response.toString());
            //获取response的body
            //System.out.println(EntityUtils.toString(response.getEntity()));
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.println("验证码发送成功" + sixBitRandom);
        return true;
    }

    @Override
    public void SendConsumer(MsmVo msmVo) {
        log.info("发送消息 预约人手机号{}", msmVo.getPhone());
    }


}
