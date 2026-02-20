package com.atfangyi.smart.venue.cloud.cmn.service.impl;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.util.MapUtils;
import com.alibaba.fastjson.JSON;
import com.atfangyi.smart.venue.cloud.cmn.mapper.DictMapper;
import com.atfangyi.smart.venue.cloud.cmn.service.DictService;
import com.atfangyi.smart.venue.cloud.model.cmn.Dict;
import com.atfangyi.smart.venue.cloud.vo.cmn.DictEeVo;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.LocalDateTime;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * <p>
 * 组织架构表 服务实现类
 * </p>
 *
 * @author atfangyi
 * @since 2025-09-08
 */
@Service
@Slf4j
public class DictServiceImpl extends ServiceImpl<DictMapper, Dict> implements DictService {

    @Autowired
    private DictMapper dictMapper;


    @Override
    @Cacheable(value = "dict", key = "#pid")
    public List<Dict> queryDict(Long pid) {
        List<Dict> dicts = dictMapper.selectList(Wrappers.lambdaQuery(Dict.class).eq(Dict::getParentId, pid));
        return dicts.stream().map(dict -> {
            dict.setHasChildren(this.HasChildrenByPid(dict.getId()));
            return dict;
        }).collect(Collectors.toList());

    }

    @Override
    public void export(HttpServletResponse response) {
        // 这里注意 有同学反应使用swagger 会导致各种问题，请直接用浏览器或者用postman
        try {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + LocalDateTime.now() + UUID.randomUUID().toString().replace("-", "").substring(0, 10) + ".xlsx");
            // 这里需要设置不关闭流
            EasyExcel.write(response.getOutputStream(), DictEeVo.class).autoCloseStream(Boolean.FALSE).sheet("数据").doWrite(dictMapper.selectList(null).stream().map(dict -> {
                DictEeVo dictEeVo = new DictEeVo();
                BeanUtils.copyProperties(dict, dictEeVo);
                return dictEeVo;
            }).collect(Collectors.toList()));
            log.info("数据导出成功");
        } catch (Exception e) {
            // 重置response
            response.reset();
            response.setContentType("application/json");
            response.setCharacterEncoding("utf-8");
            Map<String, String> map = MapUtils.newHashMap();
            map.put("status", "failure");
            map.put("message", "下载文件失败" + e.getMessage());
            try {
                response.getWriter().println(JSON.toJSONString(map));
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        }
    }

    @Override
    public List<Dict> queryDictListByDictCode(String dictCode) {
        return dictMapper.selectList(Wrappers.lambdaQuery(Dict.class).
                eq(Dict::getParentId, dictMapper.selectOne(Wrappers.lambdaQuery(Dict.class)
                        .eq(Dict::getDictCode, dictCode)).getId()));

    }

    @Override
    public List<Dict> queryDictListByParentId(Long id) {
        return dictMapper.selectList(Wrappers.lambdaQuery(Dict.class).eq(Dict::getParentId, id));
    }


    /**
     * Redis MonGoDb
     * nosql   nosql
     * 支持事务  不支持事务
     * 不支持连表  不支持连表
     * 不支持索引 支持索引
     *
     * @param id
     * @return
     */
    public boolean HasChildrenByPid(Long id) {
        return dictMapper.selectCount(Wrappers.lambdaQuery(Dict.class).eq(Dict::getParentId, id)) > 0;
    }
}
