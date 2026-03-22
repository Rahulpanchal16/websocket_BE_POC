package com.projectx.websocket.repository;

import com.projectx.websocket.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface UserRepository extends MongoRepository<User,String> {
}
