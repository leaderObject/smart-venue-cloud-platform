package com.atfangyi.smart.venue.cloud.cmn.listener;

/*
 * @Author:  方毅
 * @date:  2025/9/9 15:45
 */

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.atfangyi.smart.venue.cloud.cmn.service.DictService;
import com.atfangyi.smart.venue.cloud.model.cmn.Dict;
import com.atfangyi.smart.venue.cloud.vo.cmn.DictEeVo;
import org.springframework.beans.BeanUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class UploadDataListener extends AnalysisEventListener<DictEeVo> {

    public final Integer count = 100;

    public List<DictEeVo> dicts = new ArrayList<>();

    private DictService dictService;

    public UploadDataListener(DictService dictService) {
        this.dictService = dictService;
    }

    @Override
    public void invoke(DictEeVo dictEeVo, AnalysisContext context) {
        dicts.add(dictEeVo);
        if (dicts.size() == count) {
            if (dictService.saveBatch(dicts.stream().map(dictEeVo1 -> {
                Dict dict = new Dict();
                BeanUtils.copyProperties(dictEeVo1, dict);
                return dict;
            }).collect(Collectors.toList()))) {
                dicts.clear();
            }
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        if (dicts.size() > 0) {
            dictService.saveBatch(dicts.stream().map(dictEeVo -> {
                Dict dict = new Dict();
                BeanUtils.copyProperties(dictEeVo, dict);
                return dict;
            }).collect(Collectors.toList()));
        }
    }
}
