package com.aerosense.persistence;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface UserRepository extends MongoRepository<UserEntity, String> {
    public UserEntity findByEmailAndSystemID(String email, String systemID);
}
