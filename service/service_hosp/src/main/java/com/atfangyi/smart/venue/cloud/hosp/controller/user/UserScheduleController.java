package com.atfangyi.smart.venue.cloud.hosp.controller.user;

import com.atfangyi.smart.venue.cloud.hosp.repository.ScheduleMongoRepository;
import com.atfangyi.smart.venue.cloud.hosp.service.ScheduleService;
import com.atfangyi.smart.venue.cloud.model.hosp.Schedule;
import com.atfangyi.smart.venue.cloud.result.R;
import com.atfangyi.smart.venue.cloud.result.Result;
import com.atfangyi.smart.venue.cloud.vo.hosp.ScheduleOrderVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/*
 * @Author:  方毅
 * @date:  2025/9/28 13:44
 */
@RestController
@RequestMapping("/user/hosp/schedule")
@Api(tags = "用户预约模块")
public class UserScheduleController {

    @Autowired
    private ScheduleService scheduleService;

    @Autowired
    private ScheduleMongoRepository scheduleMongoRepository;


    @GetMapping("/getBookingScheduleRule/{page}/{limit}/{hoscode}/{depcode}")
    @ApiOperation("查询该科室预约规则")
    public Result getBookingScheduleRule(@PathVariable Long page,
                                         @PathVariable Long limit,
                                         @PathVariable String hoscode,
                                         @PathVariable String depcode) {
        return Result.ok().data(scheduleService.getBookingScheduleRule(page, limit, hoscode, depcode));
    }


    @GetMapping("/findScheduleList/{hoscode}/{depcode}/{workDate}")
    @ApiOperation("查询预约列表")
    public R findScheduleList(@PathVariable String hoscode, @PathVariable String depcode, @PathVariable String workDate) {
        return R.ok("scheduleList", scheduleService.findScheduleList(hoscode, depcode, workDate));
    }

    @GetMapping("/getSchedule/{ScheduleId}")
    @ApiOperation("查询排班数据")
    public R getSchedule(@PathVariable String ScheduleId) {
        return R.ok("schedule", scheduleService.getSchedule(ScheduleId));
    }


    @GetMapping("/queryScheduleByScheduleId/{ScheduleId}")
    @ApiOperation("查询排班数据")
    public ScheduleOrderVo  queryScheduleByScheduleId(@PathVariable String ScheduleId) {
        return scheduleService.queryScheduleByScheduleId(ScheduleId);
    }
}
