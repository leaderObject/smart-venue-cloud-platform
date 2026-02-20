package com.atfangyi.smart.venue.cloud.hosp.controller.admin;

import com.atfangyi.smart.venue.cloud.annotation.AdminLogin;
import com.atfangyi.smart.venue.cloud.hosp.repository.DepartmentMongoRepository;
import com.atfangyi.smart.venue.cloud.hosp.service.DepartmentService;
import com.atfangyi.smart.venue.cloud.result.R;
import com.atfangyi.smart.venue.cloud.result.Result;
import com.atfangyi.smart.venue.cloud.vo.hosp.DepartmentVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/*
 * @Author:  方毅
 * @date:  2025/9/18 21:03
 */
@RestController
@RequestMapping("/admin/hosp/department")
@Api(tags = "部门模块")
@Slf4j
public class AdminDepartmentController {


    @Autowired
    private DepartmentService departmentService;

    @GetMapping("/queryByHosCode/{hosCode}")
    @ApiOperation("查询部门树状")
    @AdminLogin
    public R queryByHosCode(@PathVariable String hosCode) {
        return R.ok("data", departmentService.queryByHosCode(hosCode));
    }
}
