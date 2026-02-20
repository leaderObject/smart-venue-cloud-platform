package com.atfangyi.smart.venue.cloud.hosp.repository;

/*
 * @Author:  方毅
 * @date:  2025/9/14 22:28
 */

import com.atfangyi.smart.venue.cloud.model.hosp.Hospital;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HospitalMongoRepository extends MongoRepository<Hospital, Long> {

    Hospital findByHoscode(String hoscode);


    Hospital findById(String id);


}
