package com.atfangyi.smart.venue.cloud.hosp.controller.api;

/*
 * @Author:  方毅
 * @date:  2025/9/15 13:54
 */

import com.atfangyi.smart.venue.cloud.hosp.helper.ParameterHelper;
import com.atfangyi.smart.venue.cloud.hosp.service.DepartmentService;
import com.atfangyi.smart.venue.cloud.result.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/api/hosp")
@Api(tags = "科室信息")
public class ApiDepartmentController {

    @Autowired
    private DepartmentService departmentService;


    @PostMapping("/saveDepartment")
    @ApiOperation("上传科室")
    public Result saveDepartment(HttpServletRequest request) {
        Map<String, Object> paramMap = ParameterHelper.getParamMap(request.getParameterMap());
        departmentService.saveDepartment(paramMap);
        return Result.ok();
    }

    @PostMapping("/department/list")
    @ApiOperation("查询科室")
    public Result list(HttpServletRequest request) {
        Map<String, Object> paramMap = ParameterHelper.getParamMap(request.getParameterMap());
        return Result.ok(departmentService.findByHoscode(paramMap));
    }

    @PostMapping("/department/remove")
    @ApiOperation("删除科室")
    public  Result remove(HttpServletRequest request) {
        departmentService.remove( ParameterHelper.getParamMap(request.getParameterMap()));
        return Result.ok();
    }

}
