package com.atfangyi.smart.venue.cloud.cmn.service;


import com.atfangyi.smart.venue.cloud.model.cmn.Dict;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.sql.Struct;
import java.util.List;

/**
 * <p>
 * 组织架构表 服务类
 * </p>
 *
 * @author atfangyi
 * @since 2025-09-08
 */
public interface DictService extends IService<Dict> {


    List<Dict> queryDict(Long pid);

    void export(HttpServletResponse response );


    List<Dict> queryDictListByDictCode(String dictCode);

    List<Dict> queryDictListByParentId(Long id);
}
