package com.atfangyi.smart.venue.cloud.user.service;


import com.atfangyi.smart.venue.cloud.model.user.Patient;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 就诊人表 服务类
 * </p>
 *
 * @author 方毅
 * @since 2025-09-22 13:45:32
 */
public interface PatientService extends IService<Patient> {

    List<Patient> findList(String token);

    Patient queryPatientById(String token, Long id);
}
