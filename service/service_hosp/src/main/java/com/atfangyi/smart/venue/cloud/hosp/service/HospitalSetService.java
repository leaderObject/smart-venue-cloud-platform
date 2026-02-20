package com.atfangyi.smart.venue.cloud.hosp.service;


import com.atfangyi.smart.venue.cloud.exception.YyghlException;
import com.atfangyi.smart.venue.cloud.model.hosp.HospitalSet;
import com.atfangyi.smart.venue.cloud.vo.hosp.HospitalSetQueryVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 医院设置表 服务类
 * </p>
 *
 * @author atfangyi
 * @since 2025-09-03
 */
public interface HospitalSetService extends IService<HospitalSet> {

    IPage<HospitalSet> queryPageByCondition(Long current, Long pageSize, HospitalSetQueryVo hospitalSetQueryVo) throws YyghlException;

    boolean saveHospSet(HospitalSet hospitalSet);

    boolean lockHospitalSet(Long id, Integer status);




}
