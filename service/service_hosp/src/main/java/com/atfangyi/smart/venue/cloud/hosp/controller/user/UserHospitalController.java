package com.atfangyi.smart.venue.cloud.hosp.controller.user;

/*
 * @Author:  方毅
 * @date:  2025/9/21 15:02
 */

import com.atfangyi.smart.venue.cloud.hosp.service.HospitalService;
import com.atfangyi.smart.venue.cloud.model.hosp.Hospital;
import com.atfangyi.smart.venue.cloud.result.R;
import com.atfangyi.smart.venue.cloud.vo.hosp.HospitalQueryVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;

@RestController
@RequestMapping("/user/hosp/hospital")
@Api(tags = "医院信息")
public class UserHospitalController {

    @Autowired
    private HospitalService hospitalService;

    @PostMapping("/queryPageHospital")
    @ApiOperation("查询所有医院信息")
    public R queryPageHospital(HospitalQueryVo hospitalQueryVo) {
        return R.ok("data", hospitalService.queryPage(1, 1000000, hospitalQueryVo).getContent());
    }

    @GetMapping("/queryHospitalByHosName/{HosName}")
    @ApiOperation("根据医院名查询所有医院信息")
    public R queryHospitalByHosName(@PathVariable String HosName) {
        return R.ok("data", hospitalService.queryHospitalByHosName(HosName));
    }

    @GetMapping("queryHospitalByHosCode/{HosCode}")
    @ApiOperation("根据医编码查询所有医院信息")
    public R queryHospitalByHosCode(@PathVariable String HosCode) {
        Hospital hospital = hospitalService.queryHospitalByHosCode(HosCode);
        HashMap<String, Object> map = new HashMap<>();
        map.put("hospital", hospital);
        map.put("bookingRule", hospital.getBookingRule());
        return R.ok("data",map);
    }
}
