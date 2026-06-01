package com.aerosense.persistence;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface CommandRepository extends MongoRepository<CommandEntity, String> {
}
