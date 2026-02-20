package com.atfangyi.smart.venue.cloud.hosp.controller.admin;

import com.atfangyi.smart.venue.cloud.hosp.service.ScheduleService;
import com.atfangyi.smart.venue.cloud.model.hosp.Schedule;
import com.atfangyi.smart.venue.cloud.result.R;
import com.atfangyi.smart.venue.cloud.vo.hosp.ScheduleQueryVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/*
 * @Author:  方毅
 * @date:  2025/9/20 17:06
 */
@RestController
@RequestMapping("/admin/hosp/schedule")
@Api(tags = "排班模块")
@Slf4j
public class AdminScheduleController {

    @Autowired
    private ScheduleService scheduleService;

    @GetMapping("/querySchedulePage/{page}/{limit}")
    @ApiOperation("查询排班信息分页")
    public R querySchedulePage(@PathVariable Integer page, @PathVariable Integer limit,
                               @RequestParam("hoscode") String HosCode, @RequestParam("depcode") String DepCode) {
        return R.ok("data", scheduleService.querySchedulePage(page, limit, HosCode, DepCode));
    }


    @PostMapping("/queryScheduleDetail")
    @ApiOperation("排班详情列表")
    public R queryScheduleDetail(@RequestBody ScheduleQueryVo scheduleQueryVo) {
        return R.ok("data", scheduleService.queryScheduleDetail(scheduleQueryVo));
    }

}
