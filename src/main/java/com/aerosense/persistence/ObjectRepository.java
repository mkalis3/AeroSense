package com.aerosense.persistence;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ObjectRepository extends MongoRepository<ObjectEntity, String> {

    List<ObjectEntity> findByAlias(String alias, Pageable pageable);

    List<ObjectEntity> findByAliasAndActiveTrue(String alias, Pageable pageable);

    List<ObjectEntity> findByAliasContaining(String pattern, Pageable pageable);

    List<ObjectEntity> findByAliasContainingAndActiveTrue(String pattern, Pageable pageable);

    List<ObjectEntity> findByType(String type, Pageable pageable);

    List<ObjectEntity> findByTypeAndActiveTrue(String type, Pageable pageable);

    List<ObjectEntity> findByStatus(String status, Pageable pageable);

    List<ObjectEntity> findByStatusAndActiveTrue(String status, Pageable pageable);

    List<ObjectEntity> findByTypeAndStatus(String type, String status, Pageable pageable);

    List<ObjectEntity> findByTypeAndStatusAndActiveTrue(String type, String status, Pageable pageable);

    Page<ObjectEntity> findByActiveTrue(Pageable pageable);
}
