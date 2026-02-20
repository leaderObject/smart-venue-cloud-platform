package com.atfangyi.smart.venue.cloud.hosp.service.impl;

/*
 * @Author:  方毅
 * @date:  2025/9/14 22:31
 */

import com.alibaba.fastjson.JSONObject;
import com.atfangyi.smart.venue.cloud.ServiceCmnFeign;
import com.atfangyi.smart.venue.cloud.ServiceOrderFeign;
import com.atfangyi.smart.venue.cloud.exception.ServiceException;
import com.atfangyi.smart.venue.cloud.exception.YyghlException;
import com.atfangyi.smart.venue.cloud.hosp.repository.HospitalMongoRepository;
import com.atfangyi.smart.venue.cloud.hosp.service.HospitalService;
import com.atfangyi.smart.venue.cloud.hosp.service.HospitalSetService;
import com.atfangyi.smart.venue.cloud.model.hosp.Hospital;
import com.atfangyi.smart.venue.cloud.model.hosp.HospitalSet;
import com.atfangyi.smart.venue.cloud.result.ResultEnum;
import com.atfangyi.smart.venue.cloud.util.MD5;
import com.atfangyi.smart.venue.cloud.vo.hosp.HospitalQueryVo;
import com.atfangyi.smart.venue.cloud.vo.order.OrderCountQueryVo;
import com.atfangyi.smart.venue.cloud.vo.order.OrderQueryVo;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;


@Service
@Slf4j
public class HospitalServiceImpl implements HospitalService {

    @Autowired
    private HospitalMongoRepository hospitalMongoRepository;

    @Autowired
    private HospitalSetService hospitalSetService;

    @Autowired
    private ServiceCmnFeign serviceCmnFeign;

    @Autowired
    private ServiceOrderFeign serviceOrderFeign;


    @Override
    @Transactional(propagation = Propagation.REQUIRED)
    public void saveHospital(Map<String, Object> paramMap) {
        boolean flag = false;
        String jsonString = JSONObject.toJSONString(paramMap);
        Hospital hospital = JSONObject.parseObject(jsonString, Hospital.class);
        if (hospital == null) {
            log.error("数据异常{}", hospital);
            throw new YyghlException(500001, "数据异常");
        }
        /**
         * 获取医院设置信息
         */
        HospitalSet hospitalSet = hospitalSetService.getOne(Wrappers.lambdaQuery(HospitalSet.class).eq(HospitalSet::getHoscode, hospital.getHoscode()));
        if (hospitalSet != null && paramMap.get("sign").equals(MD5.encrypt(hospitalSet.getSignKey()))) flag = true;
        Hospital mongoRepositoryByHoscode = hospitalMongoRepository.findByHoscode(hospital.getHoscode());
        //base64转码中+ 会变成 “ ”
        hospital.setLogoData(hospital.getLogoData().replaceAll(" ", "+"));
        if (flag) {
            if (mongoRepositoryByHoscode == null) {
                //当前mongo中没有该数据
                hospital.setCreateTime(new Date());
                hospital.setUpdateTime(new Date());
                hospital.setIsDeleted(0);
                hospital.setStatus(0);
                hospitalMongoRepository.save(hospital);
            } else {
                hospital.setUpdateTime(new Date());
                hospital.setIsDeleted(0);
                hospital.setStatus(0);
                hospital.setId(mongoRepositoryByHoscode.getId());
                hospitalMongoRepository.save(hospital);
            }
        } else {
            log.error("数据出现错误,{},{}", hospital.getHoscode(), MD5.encrypt(hospitalSet.getHoscode()));
            throw new YyghlException(200001, "数据出现错误");
        }
    }

    @Override
    public Hospital show(Map<String, Object> paramMap) {
        Hospital byHoscode = hospitalMongoRepository.findByHoscode(paramMap.get("hoscode").toString());
        //验签
        this.verifySign(byHoscode.getHoscode(), paramMap.get("sign").toString());
        return byHoscode;
    }

    @Override
    public Page<Hospital> queryPage(Integer page, Integer limit, HospitalQueryVo hospitalQueryVo) {
        PageRequest pageRequest = PageRequest.of(page - 1, limit);
        Page<Hospital> hospitals = hospitalMongoRepository.findAll(pageRequest);
        log.info("原数据{}", hospitals.getContent());
        hospitals.get().forEach(hospital1 -> {
            HashMap<String, Object> map = new HashMap<>();
            map.put("fullAddress", this.FullAddress(hospital1.getProvinceCode(), hospital1.getCityCode(), hospital1.getDistrictCode()));
            map.put("hostypeString", serviceCmnFeign.queryDictValue(hospital1.getHostype()));
            hospital1.setParam(map);
        });
        return hospitals;
    }

    public String FullAddress(String provinceCode, String cityCode, String districtCode) {
        String ProvinceName = serviceCmnFeign.queryDictValue(provinceCode);
        log.info("ProvinceName{}", ProvinceName);
        String CityName = serviceCmnFeign.queryDictValue(cityCode);
        log.info("CityName{}", CityName);
        String DistrictName = serviceCmnFeign.queryDictValue(districtCode);
        log.info("DistrictName{}", DistrictName);
        return ProvinceName + CityName + DistrictName;
    }

    @Override
    public Map<String, Object> getHospital(String id) {
        Hospital repositoryById = hospitalMongoRepository.findById(id);
        if (repositoryById != null) {
            return Stream.of(repositoryById).map(hospital -> {
                HashMap<String, Object> map = new HashMap<>();
                HashMap<String, Object> params = new HashMap<>();
                params.put("fullAddress", this.FullAddress(hospital.getProvinceCode(), hospital.getCityCode(), hospital.getDistrictCode()));
                params.put("hostypeString", serviceCmnFeign.queryDictValue(hospital.getHostype()));
                hospital.setParam(params);
                map.put("hospital", hospital);
                return map;
            }).toList().get(0);
        }
        throw new ServiceException(ResultEnum.DATA_FAILED);
    }

    @Override
    public List<Hospital> queryHospitalByHosName(String hosName) {
        Hospital hospital = new Hospital();
        hospital.setHosname(hosName);
        return hospitalMongoRepository.findAll(Example.of(hospital, ExampleMatcher.matching().withMatcher("hosname", ExampleMatcher.GenericPropertyMatchers.contains()).withIgnoreCase(true)));
    }

    @Override
    public Hospital queryHospitalByHosCode(String hosCode) {
        Hospital byHoscode = hospitalMongoRepository.findByHoscode(hosCode);
        if (byHoscode == null) {
            log.error("数据异常{}", byHoscode);
            throw new YyghlException(500, "数据异常");
        }
        HashMap<String, Object> map = new HashMap<>();
        map.put("hostypeString", serviceCmnFeign.queryDictValue(byHoscode.getHostype()));
        byHoscode.setParam(map);

        return byHoscode;
    }

    @Override
    public Map<String, Object> queryOrderModelView(OrderCountQueryVo orderCountQueryVo) {
        return serviceOrderFeign.dataModel(orderCountQueryVo);
    }

    @Override
    public boolean updateHospitalStatus(String id, Integer status) {
        Hospital hospital = new Hospital();
        hospital.setId(id);
        return hospitalMongoRepository.findOne(Example.of(hospital)).map(hospital1 -> {
            hospital1.setStatus(status);
            hospital1.setUpdateTime(new Date());
            hospitalMongoRepository.save(hospital1);
            return true;
        }).orElse(false);

    }

    /**
     * 公共验签方法
     */
    public void verifySign(String hoscode, String sing) {
        HospitalSet hospitalSet = hospitalSetService.getOne(Wrappers.lambdaQuery(HospitalSet.class).eq(HospitalSet::getHoscode, hoscode));
        String verifySign = MD5.encrypt(hospitalSet.getSignKey());
        if (!(verifySign.equals(sing))) {
            log.error("数据验签失败{},{}", verifySign, sing);
            throw new YyghlException(200001, "验签失败");
        }
    }

}
