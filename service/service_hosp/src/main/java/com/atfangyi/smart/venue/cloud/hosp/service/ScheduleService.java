package com.atfangyi.smart.venue.cloud.hosp.service;

/*
 * @Author:  方毅
 * @date:  2025/9/15 20:58
 */

import com.atfangyi.smart.venue.cloud.model.hosp.Schedule;
import com.atfangyi.smart.venue.cloud.vo.hosp.ScheduleOrderVo;
import com.atfangyi.smart.venue.cloud.vo.hosp.ScheduleQueryVo;
import com.atfangyi.smart.venue.cloud.vo.order.OrderMqVo;
import org.springframework.data.domain.Page;

import java.util.Date;
import java.util.List;
import java.util.Map;

public interface ScheduleService {
    void saveSchedule(Map<String, Object> paramMap);

    Page<Schedule> findByHoscode(Map<String, Object> paramMap);

    void remove(Map<String, Object> objectMap);

    Map<String, Object> querySchedulePage(Integer page, Integer limit, String hosCode, String depCode);

    List<Schedule> queryScheduleDetail(ScheduleQueryVo scheduleQueryVo);

    Map<String, Object> getBookingScheduleRule(Long page, Long limit, String hoscode, String depcode);

    List<Schedule> findScheduleList(String hoscode, String depcode, String workDate);

    Object getSchedule(String scheduleId);

    ScheduleOrderVo queryScheduleByScheduleId(String scheduleId);

    void updateSchedule(OrderMqVo orderMqVo);

    void updateScheduleById(OrderMqVo orderMqVo);

}
