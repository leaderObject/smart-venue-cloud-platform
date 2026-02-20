package com.atfangyi.smart.venue.cloud.hosp.controller.admin;

import com.atfangyi.smart.venue.cloud.annotation.AdminLogin;
import com.atfangyi.smart.venue.cloud.hosp.service.HospitalSetService;
import com.atfangyi.smart.venue.cloud.model.hosp.HospitalSet;
import com.atfangyi.smart.venue.cloud.result.Result;
import com.atfangyi.smart.venue.cloud.vo.hosp.HospitalSetQueryVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 医院设置表 前端控制器
 * </p>
 *
 * @author atfangyi
 * @since 2025-09-03
 */
@RestController
@RequestMapping("/admin/hosp/hospital-set")
@Api(tags = "医院设置模块")
@Slf4j
public class AdminHospitalSetController {

    @Autowired
    private HospitalSetService hospitalSetService;

    @GetMapping("queryAll")
    @ApiOperation(value = "查询所有医院设置")
    @AdminLogin
    public Result<List<HospitalSet>> queryAll() {
        return Result.ok(hospitalSetService.list());
    }

    @DeleteMapping("/remove/{id}")
    @ApiOperation(value = "删除医院设置")
    @AdminLogin
    public Result remove(@PathVariable Long id) {
        Result result = new Result<>();
        result.setMessage(hospitalSetService.removeById(id) ? "删除成功" : "删除失败");
        result.setCode(200);
        return result;
    }


    @PostMapping("/queryPageByCondition/{current}/{PageSize}")
    @ApiOperation(value = "根据相应条件进行分页查询数据")
    public Result<IPage<HospitalSet>> queryPageByCondition(@PathVariable Long current, @PathVariable Long PageSize, @RequestBody(required = false) HospitalSetQueryVo hospitalSetQueryVo) {
        return Result.ok(hospitalSetService.queryPageByCondition(current, PageSize, hospitalSetQueryVo));
    }


    @GetMapping("/getHospSet/{id}")
    @ApiOperation(value = "根据ID查询医院设置")
    public Result<HospitalSet> getHospSet(@PathVariable Long id) {
        return Result.ok(hospitalSetService.getById(id));
    }


    @PostMapping("/saveOrUpdate")
    @ApiOperation(value = "保存or修改接口")
    public Result saveOrUpdate(@RequestBody HospitalSet hospitalSet) {
        return Result.ok(hospitalSetService.saveOrUpdate(hospitalSet));
    }


    @PutMapping("/updateHospSet")
    @ApiOperation(value = "根据ID修改医院设置")
    public Result updateHospSet(@RequestBody HospitalSet hospitalSet) {
        return hospitalSetService.updateById(hospitalSet) ? Result.ok() : Result.fail();
    }


    @DeleteMapping("/batchRemove")
    @ApiOperation("批量删除医院设置")
    public Result batchRemove(@RequestBody List<Long> ids) {
        Result result = new Result<>();
        result.setCode(200);
        result.setMessage(hospitalSetService.removeByIds(ids) ? "删除成功" : "删除失败");
        return result;
    }

    @PutMapping("/lockHospitalSet/{id}/{status}")
    @ApiOperation("医院设置锁定和解锁")
    public Result lockHospitalSet(@PathVariable Long id, @PathVariable Integer status) {
        return hospitalSetService.lockHospitalSet(id, status) ? Result.ok() : Result.fail();
    }

}
