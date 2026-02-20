package com.atfangyi.smart.venue.cloud.hosp.repository;

import com.atfangyi.smart.venue.cloud.model.acl.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/*
 * @Author:  方毅
 * @date:  2025/9/11 20:33
 */
@Repository
public interface UserRepository  extends MongoRepository<User,String> {
}
