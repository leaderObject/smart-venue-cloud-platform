package com.atfangyi.smart.venue.cloud.user.controller.api;

import com.atfangyi.smart.venue.cloud.model.user.Patient;
import com.atfangyi.smart.venue.cloud.result.R;
import com.atfangyi.smart.venue.cloud.result.Result;
import com.atfangyi.smart.venue.cloud.user.service.PatientService;
import com.atfangyi.smart.venue.cloud.util.JwtHelper;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 就诊人表 前端控制器
 * </p>
 *
 * @author 方毅
 * @since 2025-09-22 13:45:32
 */
@RestController
@RequestMapping("/user/patient")
public class PatientController {

    @Autowired
    private PatientService patientService;


    @GetMapping("/findList")
    @ApiOperation("查询就诊人信息")
    public Result findList(@RequestHeader("token") String token) {
        return Result.ok().data(patientService.findList(token));
    }

    @PostMapping("/queryPatientById/{Id}")
    @ApiOperation("根据Id和token查询就诊人信息")
    public R queryPatientById(@RequestHeader("token") String token, @PathVariable Long Id) {

        Patient patient = patientService.queryPatientById(token, Id);
        return R.ok("patient", patient);
    }

    @PostMapping("/savePatientInfo")
    @ApiOperation("保存就诊人信息")
    public Result savePatientInfo(@RequestBody Patient patient, @RequestHeader("token") String token) {
        patient.setUserId(JwtHelper.getUserId(token));
        if (patient.getId() == null) {
            patientService.save(patient);
        } else {
            patientService.updateById(patient);
        }
        return Result.ok();
    }

    @DeleteMapping("/removePatient/{id}")
    @ApiOperation("删除就诊人信息")
    public Result removePatient(@PathVariable Long id) {
        return patientService.removeById(id) ? Result.ok() : Result.fail();

    }

    @ApiOperation("查询所有就诊人信息")
    @GetMapping("/queryAllPatient")
    public R queryAllPatient() {
        return R.ok("list",
                patientService.list().stream().filter(patient -> Integer.valueOf(patient.getStatus()) == 1).collect(Collectors.toList()));
    }

    @ApiOperation("根据就诊人Id查询就诊人信息")
    @GetMapping("/queryPatientById/{Id}")
    public Patient patient(@PathVariable Long Id) {
        return patientService.getById(Id);
    }

}
