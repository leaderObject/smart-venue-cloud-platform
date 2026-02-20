package com.atfangyi.smart.venue.cloud.hosp.controller.user;

import com.atfangyi.smart.venue.cloud.hosp.service.DepartmentService;
import com.atfangyi.smart.venue.cloud.model.hosp.Department;
import com.atfangyi.smart.venue.cloud.result.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/*
 * @Author:  方毅
 * @date:  2025/9/21 16:23
 */
@RestController
@RequestMapping("/user/hosp/department")
@Api(tags = "科室信息")
public class UserDepartmentController {

    @Autowired
    private DepartmentService departmentService;

    @GetMapping("/queryDepartmentsByHosCode/{HosCode}")
    @ApiOperation("根据医院编号查询科室信息")
    public R queryDepartmentsByHosCode(@PathVariable String HosCode) {
        return R.ok("list", departmentService.queryDepartmentsByHosCode(HosCode));
    }

}
