package com.atfangyi.smart.venue.cloud.hosp.service;

/*
 * @Author:  方毅
 * @date:  2025/9/14 22:31
 */

import com.atfangyi.smart.venue.cloud.model.hosp.Hospital;
import com.atfangyi.smart.venue.cloud.vo.hosp.HospitalQueryVo;
import com.atfangyi.smart.venue.cloud.vo.order.OrderCountQueryVo;
import com.atfangyi.smart.venue.cloud.vo.order.OrderQueryVo;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Map;

public interface HospitalService {
    void saveHospital(Map<String, Object> paramMap);

    Hospital show(Map<String, Object> paramMap);

    Page<Hospital> queryPage(Integer page, Integer limit, HospitalQueryVo hospitalQueryVo);

    boolean updateHospitalStatus(String id, Integer status);

    Map<String, Object> getHospital(String id);

    List<Hospital> queryHospitalByHosName(String hosName);

    Hospital queryHospitalByHosCode(String hosCode);

    Map<String, Object> queryOrderModelView(OrderCountQueryVo  orderCountQueryVo);
}
