package com.atfangyi.smart.venue.cloud.hosp.controller.api;

import com.atfangyi.smart.venue.cloud.hosp.helper.ParameterHelper;
import com.atfangyi.smart.venue.cloud.hosp.service.ScheduleService;
import com.atfangyi.smart.venue.cloud.model.hosp.Schedule;
import com.atfangyi.smart.venue.cloud.result.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/*
 * @Author:  方毅
 * @date:  2025/9/15 20:53
 */
@RestController
@RequestMapping("/api/hosp")
@Api(tags = "排班信息")
public class ApiScheduleController {

    @Autowired
    private ScheduleService scheduleService;

    @PostMapping("/saveSchedule")
    @ApiOperation("上传排班")
    public Result saveSchedule(HttpServletRequest request) {
        Map<String, Object> paramMap = ParameterHelper.getParamMap(request.getParameterMap());
        scheduleService.saveSchedule(paramMap);
        return Result.ok();

    }

    @PostMapping("/schedule/list")
    @ApiOperation("查询排班")
    public Result<Page<Schedule>> list(HttpServletRequest request) {
        Map<String, Object> paramMap = ParameterHelper.getParamMap(request.getParameterMap());
        return Result.ok(scheduleService.findByHoscode(paramMap));
    }

    @PostMapping("/schedule/remove")
    @ApiOperation("删除排班信息")
    public Result remove(HttpServletRequest request) {
        Map<String, Object> objectMap = ParameterHelper.getParamMap(request.getParameterMap());
        scheduleService.remove(objectMap);
        return Result.ok();
    }
}
