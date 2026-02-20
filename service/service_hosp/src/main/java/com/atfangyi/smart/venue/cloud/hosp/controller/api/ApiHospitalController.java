package com.atfangyi.smart.venue.cloud.hosp.controller.api;

/*
 * @Author:  方毅
 * @date:  2025/9/14 22:18
 */

import com.atfangyi.smart.venue.cloud.hosp.helper.ParameterHelper;
import com.atfangyi.smart.venue.cloud.hosp.service.HospitalService;
import com.atfangyi.smart.venue.cloud.model.hosp.Hospital;
import com.atfangyi.smart.venue.cloud.result.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/api/hosp")
@Api(tags = "上传医院")
public class ApiHospitalController {

    @Autowired
    private HospitalService hospitalService;

    //上传医院提交接口
    @PostMapping("/saveHospital")
    @ApiOperation("上传医院提交接口")
    public Result saveHospital(HttpServletRequest servletRequest) {
        Map<String, Object> paramMap = ParameterHelper.getParamMap(servletRequest.getParameterMap());
        hospitalService.saveHospital(paramMap);
        return Result.ok();
    }

    @PostMapping("/hospital/show")
    @ApiOperation("查询医院接口")
    public  Result<Hospital> show(HttpServletRequest servletRequest) {
        Map<String, Object> paramMap = ParameterHelper.getParamMap(servletRequest.getParameterMap());
        return Result.ok( hospitalService.show(paramMap));
    }

}
