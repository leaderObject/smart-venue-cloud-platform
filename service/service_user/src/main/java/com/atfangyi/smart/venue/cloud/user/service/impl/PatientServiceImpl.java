package com.atfangyi.smart.venue.cloud.user.service.impl;


import com.atfangyi.smart.venue.cloud.ServiceCmnFeign;
import com.atfangyi.smart.venue.cloud.model.user.Patient;
import com.atfangyi.smart.venue.cloud.user.mapper.PatientMapper;
import com.atfangyi.smart.venue.cloud.user.service.PatientService;
import com.atfangyi.smart.venue.cloud.util.JwtHelper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 就诊人表 服务实现类
 * </p>
 *
 * @author 方毅
 * @since 2025-09-22 13:45:32
 */
@Service
@Slf4j
public class PatientServiceImpl extends ServiceImpl<PatientMapper, Patient> implements PatientService {

    @Autowired
    private PatientMapper patientMapper;

    @Autowired
    private ServiceCmnFeign serviceCmnFeign;


    @Override
    public List<Patient> findList(String token) {
        LambdaQueryWrapper<Patient> patientLambdaQueryWrapper = new LambdaQueryWrapper<>();
        patientLambdaQueryWrapper.eq(Patient::getUserId, JwtHelper.getUserId(token));
        List<Patient> patients = patientMapper.selectList(patientLambdaQueryWrapper);
        patients.stream().peek(patient -> {
            patient.getParam().put("certificatesTypeString", patient.getCertificatesType());
        });
        return patients;
    }

    @Override
    public Patient queryPatientById(String token, Long id) {
        Patient patient = patientMapper.selectOne(Wrappers.lambdaQuery(Patient.class).
                eq(Patient::getUserId, JwtHelper.getUserId(token)).and(patientLambdaQueryWrapper -> {
                    patientLambdaQueryWrapper.eq(Patient::getId, id);
                }));
        patient.getParam().put("certificatesTypeString",serviceCmnFeign.queryDictValue(patient.getCertificatesType()));
        patient.getParam().put("provinceString",serviceCmnFeign.queryDictValue(patient.getProvinceCode()));
        patient.getParam().put("cityString",serviceCmnFeign.queryDictValue(patient.getCityCode()));
        patient.getParam().put("districtString",serviceCmnFeign.queryDictValue(patient.getDistrictCode()));
        return patient;
    }
}
