package com.atfangyi.smart.venue.cloud.cmn.controller;

import com.alibaba.excel.EasyExcel;
import com.atfangyi.smart.venue.cloud.annotation.AdminLogin;
import com.atfangyi.smart.venue.cloud.cmn.listener.UploadDataListener;
import com.atfangyi.smart.venue.cloud.cmn.service.DictService;
import com.atfangyi.smart.venue.cloud.model.cmn.Dict;
import com.atfangyi.smart.venue.cloud.result.R;
import com.atfangyi.smart.venue.cloud.result.Result;
import com.atfangyi.smart.venue.cloud.vo.cmn.DictEeVo;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Wrapper;
import java.util.List;

/**
 * <p>
 * 组织架构表 前端控制器
 * </p>
 * @author atfangyi
 * @since 2025-09-08
 */
@RestController
@RequestMapping("/admin/cmn/dict")
@Api(tags = "字典模块")
public class DictController {

    @Autowired
    private DictService dictService;


    @GetMapping("/queryDict/{pid}")
    @ApiOperation("查询所有字典信息及其子数据")
    public Result<List<Dict>> queryDict(@PathVariable() Long pid) {
        return Result.ok().data(dictService.queryDict(pid));
    }

    @GetMapping("/export")
    @ApiOperation("数据导出为excel")
    public void export(HttpServletResponse response) {
        dictService.export(response);
    }


    @RequestMapping("/import")
    @ApiOperation("数据导入")
    @CacheEvict(value = "dict", allEntries = true)
    public void importExcel(MultipartFile file) {
        try {
            EasyExcel.read(file.getInputStream(), DictEeVo.class, new UploadDataListener(dictService)).sheet().doRead();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @PostMapping("/queryDictValue/{value}")
    @ApiOperation("查询字典名")
    public String queryDictValue(@PathVariable String value) {
        return dictService.getOne(Wrappers.lambdaQuery(Dict.class).eq(Dict::getValue, value).last("and id !=1")).getName();
    }

    @GetMapping("/queryDictListByDictCode/{DictCode}")
    @ApiOperation("根据DictCode查询数据")
    public R queryDictListByDictCode(@PathVariable String DictCode) {

        return R.ok("list", dictService.queryDictListByDictCode(DictCode));
    }

    @GetMapping("/queryDictListByParentId/{Id}")
    @ApiOperation("查询子节点数据字典")
    public R queryDictListByParentId(@PathVariable Long Id) {
        return R.ok("list", dictService.queryDictListByParentId(Id));
    }
}

