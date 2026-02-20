package com.atfangyi.smart.venue.cloud.job;

import com.atfangyi.smart.venue.cloud.mq.RabbitService;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/*
 * @Author:  方毅
 * @date:  2025/10/9 15:06
 */
@Component
public class PatientTaskJob {

    @Autowired
    private RabbitService rabbitService;

    /**
     * s  m  h  dayofmonth  month dayofweek  year  dayofweek or dayofmonth must be one ?
     * /n 每隔多少n执行
     * ? 随意
     * 1，2，3，4，，，， 不连续
     * dayofweel   例如6#3 第三周的星期5
     * L 表示某域上的最后一个值
     * W 某域的离指定最近的工作日 只能放在day of month中
     */
    @Scheduled(cron = "0 0 16 * * ?")
    public void PatientTask() {
        /**
         * 提醒患者
         */
        System.out.println("定时任务执行了"+new DateTime().toString("yyy-MM-dd"));
        rabbitService.sendMessage("order","PatientTaskJob",new DateTime().toString("yyyy-MM-dd"));
    }
}
