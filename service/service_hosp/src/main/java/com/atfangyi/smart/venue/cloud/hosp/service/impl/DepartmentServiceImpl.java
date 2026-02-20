package com.atfangyi.smart.venue.cloud.hosp.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.atfangyi.smart.venue.cloud.exception.YyghlException;
import com.atfangyi.smart.venue.cloud.hosp.repository.DepartmentMongoRepository;
import com.atfangyi.smart.venue.cloud.hosp.service.DepartmentService;
import com.atfangyi.smart.venue.cloud.model.hosp.Department;
import com.atfangyi.smart.venue.cloud.vo.hosp.DepartmentVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/*
 * @Author:  方毅
 * @date:  2025/9/15 13:56
 */
@Slf4j
@Service
public class DepartmentServiceImpl implements DepartmentService {

    @Autowired
    private DepartmentMongoRepository departmentMongoRepository;

    @Autowired
    private HospitalServiceImpl hospitalService;

    @Resource
    private RedisTemplate redisTemplate;

    

    @Override
    public void saveDepartment(Map<String, Object> paramMap) {

        /**
         * switch data
         */
        String jsonString = JSONObject.toJSONString(paramMap);
        Department Parsedepartment = JSONObject.parseObject(jsonString, Department.class);
        //验签
        hospitalService.verifySign(paramMap.get("hoscode").toString(), paramMap.get("sign").toString());
        /**
         * 查询mongo中是否有该科室
         */
        Department department = departmentMongoRepository.
                findByHoscodeAndDepcode(paramMap.get("hoscode").toString(), paramMap.get("depcode").toString());
        Parsedepartment.setIsDeleted(0);
        Parsedepartment.setUpdateTime(new Date());
        if (department == null) Parsedepartment.setCreateTime(new Date());
        else Parsedepartment.setId(department.getId());
        departmentMongoRepository.save(Parsedepartment);
    }

    /**
     * 附带分页信息
     *
     * @param paramMap
     * @return
     */
    @Override
    public Page<Department> findByHoscode(Map<String, Object> paramMap) {
        PageRequest pageRequest = PageRequest.of(Integer.valueOf(paramMap.get("page").toString()),
                Integer.valueOf(paramMap.get("limit").toString()), Sort.by(Sort.Order.desc("createTime")));
        Department department = new Department();
        department.setHoscode(paramMap.get("hoscode").toString());
        return departmentMongoRepository.findAll(Example.of(department, ExampleMatcher.matching().
                withStringMatcher(ExampleMatcher.StringMatcher.DEFAULT)), pageRequest);

    }

    @Override
    public void remove(Map<String, Object> paramMap) {
        if (departmentMongoRepository.removeByHoscodeAndDepcode(paramMap.get("hoscode").toString(), paramMap.get("depcode").toString()) <= 0)
            throw new YyghlException(20001, "删除失败");
    }

    @Override
    public List<DepartmentVo> queryByHosCode(String hosCode) {
        if (StringUtils.isEmpty(hosCode)) {
            log.error("数据异常{}", hosCode);
            throw new YyghlException(20001, "数据异常");
        }
        Department department = new Department();
        department.setHoscode(hosCode);
        //查询该医院下所有的科室
        ArrayList<DepartmentVo> BigNameDepartmentVos = new ArrayList<>();
        List<Department> departmentList = departmentMongoRepository.findAll(Example.of(department));
        for (Map.Entry<String, List<Department>> stringListEntry :
                departmentList.stream().collect(Collectors.groupingBy(Department::getBigcode)).entrySet()) {
            DepartmentVo departmentVo = new DepartmentVo();
            List<Department> departments = stringListEntry.getValue();
            departmentVo.setDepcode(stringListEntry.getKey());
            departmentVo.setDepname(departments.get(0).getBigname());
            departmentVo.setChildren(departments.stream().map(department1 -> {
                DepartmentVo vo = new DepartmentVo();
                BeanUtils.copyProperties(department1, vo);
                return vo;
            }).collect(Collectors.toList()));
            BigNameDepartmentVos.add(departmentVo);
        }
        return BigNameDepartmentVos;
    }

    @Override
    public List<DepartmentVo> queryDepartmentsByHosCode(String hosCode) {
        ArrayList<DepartmentVo> departmentVos = new ArrayList<>();
        for (Map.Entry<String, List<Department>> listEntry : departmentMongoRepository.findByHoscode(hosCode).stream().
                collect(Collectors.groupingBy(Department::getBigcode)).entrySet()) {
            DepartmentVo departmentVo = new DepartmentVo();
            String depcode = listEntry.getValue().get(0).getBigcode();
            String depname = listEntry.getValue().get(0).getBigname();
            departmentVo.setDepcode(depcode);
            departmentVo.setDepname(depname);
            departmentVo.setChildren(departmentMongoRepository.findByBigcode(listEntry.getKey()).stream().map(department -> {
                DepartmentVo departmentVo1 = new DepartmentVo();
                BeanUtils.copyProperties(department, departmentVo1);
                return departmentVo1;
            }).collect(Collectors.toList()));
            departmentVos.add(departmentVo);
        }
        return departmentVos;
    }

    @Override
    public Department getDepartment(String hoscode, String depcode) {
        return departmentMongoRepository.findByHoscodeAndDepcode(hoscode, depcode);
    }
}
