package com.atfangyi.smart.venue.cloud.hosp.service.impl;


import com.atfangyi.smart.venue.cloud.hosp.mapper.HospitalSetMapper;
import com.atfangyi.smart.venue.cloud.hosp.service.HospitalSetService;
import com.atfangyi.smart.venue.cloud.model.hosp.HospitalSet;
import com.atfangyi.smart.venue.cloud.util.MD5;
import com.atfangyi.smart.venue.cloud.vo.hosp.HospitalSetQueryVo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Random;

/**
 * <p>
 * 医院设置表 服务实现类
 * </p>
 *
 * @author atfangyi
 * @since 2025-09-03
 */
@Service
@Slf4j
public class HospitalSetServiceImpl extends ServiceImpl<HospitalSetMapper, HospitalSet> implements HospitalSetService {

    @Autowired
    private HospitalSetMapper hospitalSetMapper;


    @Override
    public IPage<HospitalSet> queryPageByCondition(Long current, Long pageSize, HospitalSetQueryVo hospitalSetQueryVo) {
        Page<HospitalSet> hospitalSetPage = new Page<>(current, pageSize);
        LambdaQueryWrapper<HospitalSet> hospitalSetLambdaQueryWrapper = new LambdaQueryWrapper<>();
        if (!StringUtils.isEmpty(hospitalSetQueryVo)) {
            hospitalSetLambdaQueryWrapper.eq(!StringUtils.isEmpty(hospitalSetQueryVo.getHoscode()), HospitalSet::getHoscode, hospitalSetQueryVo.getHoscode());
            hospitalSetLambdaQueryWrapper.like(!StringUtils.isEmpty(hospitalSetQueryVo.getHosname()), HospitalSet::getHosname, hospitalSetQueryVo.getHosname());
        }
        return hospitalSetMapper.selectPage(hospitalSetPage, hospitalSetLambdaQueryWrapper);

    }

    @Override
    public boolean saveHospSet(HospitalSet hospitalSet) {
        hospitalSet.setSignKey(MD5.encrypt(System.currentTimeMillis() + new Random().nextInt(10000) + ""));
        hospitalSetMapper.insert(hospitalSet);
        return true;
    }

    @Override
    public boolean lockHospitalSet(Long id, Integer status) {
        HospitalSet hospitalSet = hospitalSetMapper.selectById(id);
        hospitalSet.setStatus(status);
        return hospitalSetMapper.updateById(hospitalSet) != 0;
    }


}
