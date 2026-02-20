package com.atfangyi.smart.venue.cloud.hosp.controller.admin;

import com.atfangyi.smart.venue.cloud.annotation.AdminLogin;
import com.atfangyi.smart.venue.cloud.hosp.service.HospitalService;
import com.atfangyi.smart.venue.cloud.model.hosp.Hospital;
import com.atfangyi.smart.venue.cloud.result.R;
import com.atfangyi.smart.venue.cloud.result.Result;
import com.atfangyi.smart.venue.cloud.vo.hosp.HospitalQueryVo;
import com.atfangyi.smart.venue.cloud.vo.order.OrderCountQueryVo;
import com.atfangyi.smart.venue.cloud.vo.order.OrderQueryVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/*
 * @Author:  方毅
 * @date:  2025/9/16 21:24
 */
@RestController
@RequestMapping("/admin/hosp/hospital")
@Api(tags = "医院模块")
@Slf4j
public class AdminHospitalController {

    @Autowired
    private HospitalService hospitalService;

    @PostMapping("/queryPage/{page}/{limit}")
    @ApiOperation("查询医院分页信息")
    @AdminLogin
    public R queryPage(@PathVariable Integer page, @PathVariable Integer limit, @RequestBody(required = false) HospitalQueryVo hospitalQueryVo) {
        return R.ok("data", hospitalService.queryPage(page, limit, hospitalQueryVo));
    }

    @PutMapping("/UpdateHospitalStatus/{id}/{status}")
    @ApiOperation("更新医院状态")
    @AdminLogin
    public Result updateHospitalStatus(@PathVariable String id, @PathVariable Integer status) {
        return hospitalService.updateHospitalStatus(id, status) ? Result.ok() : Result.fail();
    }

    @GetMapping("/getHospital/{id}")
    @ApiOperation("查询医院")
    @AdminLogin
    public R getHospital(@PathVariable String id) {
        return R.ok("data", hospitalService.getHospital(id));
    }

    @PostMapping("/queryOrderModelView")
    @ApiOperation("查询订单模型视图")
    @AdminLogin
    public R queryOrderModelView(@RequestBody OrderCountQueryVo orderCountQueryVo) {
        return R.ok("data", hospitalService.queryOrderModelView(orderCountQueryVo));
    }
}
