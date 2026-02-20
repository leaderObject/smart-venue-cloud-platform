package com.atfangyi.smart.venue.cloud.hosp.repository;

/*
 * @Author:  方毅
 * @date:  2025/9/15 13:55
 */

import com.atfangyi.smart.venue.cloud.model.hosp.Department;
import com.atfangyi.smart.venue.cloud.vo.hosp.DepartmentVo;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DepartmentMongoRepository extends MongoRepository<Department, String> {

    Department findByHoscodeAndDepcode(String hoscode, String depcode);

    Long  removeByHoscodeAndDepcode(String hoscode, String depcode);

    List<Department> findByHoscode(String  Hoscode);

    List<Department> findByBigcode(String code);


    Department findByDepcode(String depcode);
}
