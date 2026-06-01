package com.aerosense.persistence;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface IdHelperRepository extends MongoRepository<IdHelperEntity, String> {
}
