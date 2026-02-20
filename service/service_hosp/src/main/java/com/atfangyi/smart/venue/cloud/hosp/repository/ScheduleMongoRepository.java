package com.atfangyi.smart.venue.cloud.hosp.repository;

/*
 * @Author:  方毅
 * @date:  2025/9/15 20:56
 */

import com.atfangyi.smart.venue.cloud.model.hosp.Schedule;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ScheduleMongoRepository extends MongoRepository<Schedule, String> {
    Schedule findByHoscodeAndHosScheduleId(String hoscode, String hosScheduleId);

    Integer removeByHoscodeAndHosScheduleId(String hoscode, String hosScheduleId) ;

    Schedule findByHoscodeAndDepcode(String hoscode, String depcode);
    
    



}
