package com.atfangyi.smart.venue.cloud.hosp.service;

import com.atfangyi.smart.venue.cloud.model.hosp.Department;
import com.atfangyi.smart.venue.cloud.vo.hosp.DepartmentVo;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Map;

/*
 * @Author:  方毅
 * @date:  2025/9/15 13:56
 */
public interface DepartmentService {
    void saveDepartment(Map<String, Object> paramMap);

    Page<Department> findByHoscode(Map<String, Object> paramMap);

    void remove(Map<String, Object> paramMap);

    List<DepartmentVo> queryByHosCode(String hosCode);

    List<DepartmentVo> queryDepartmentsByHosCode(String hosCode);

    Department getDepartment(String hoscode, String depcode);
}
