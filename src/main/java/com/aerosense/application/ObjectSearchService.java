package com.aerosense.application;

import java.util.List;
import java.util.function.Function;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aerosense.persistence.ObjectEntity;
import com.aerosense.persistence.ObjectRepository;
import com.aerosense.persistence.UserRole;

@Service
public class ObjectSearchService {

    private final ObjectRepository objectRepository;
    private final ObjectConverter objectConverter;

    public ObjectSearchService(ObjectRepository objectRepository, ObjectConverter objectConverter) {
        this.objectRepository = objectRepository;
        this.objectConverter = objectConverter;
    }

    @Transactional(readOnly = true)
    public List<ObjectBoundary> getAll(UserRole userRole, int size, int page) {
        return findVisible(
                userRole,
                pageable -> objectRepository.findAll(pageable).getContent(),
                pageable -> objectRepository.findByActiveTrue(pageable).getContent(),
                size,
                page);
    }

    @Transactional(readOnly = true)
    public List<ObjectBoundary> searchByAlias(UserRole userRole, String alias, int size, int page) {
        return findVisible(
                userRole,
                pageable -> objectRepository.findByAlias(alias, pageable),
                pageable -> objectRepository.findByAliasAndActiveTrue(alias, pageable),
                size,
                page);
    }

    @Transactional(readOnly = true)
    public List<ObjectBoundary> searchByAliasPattern(UserRole userRole, String pattern, int size, int page) {
        return findVisible(
                userRole,
                pageable -> objectRepository.findByAliasContaining(pattern, pageable),
                pageable -> objectRepository.findByAliasContainingAndActiveTrue(pattern, pageable),
                size,
                page);
    }

    @Transactional(readOnly = true)
    public List<ObjectBoundary> searchByType(String type, UserRole userRole, int size, int page) {
        return findVisible(
                userRole,
                pageable -> objectRepository.findByType(type, pageable),
                pageable -> objectRepository.findByTypeAndActiveTrue(type, pageable),
                size,
                page);
    }

    @Transactional(readOnly = true)
    public List<ObjectBoundary> searchByStatus(String status, UserRole userRole, int size, int page) {
        return findVisible(
                userRole,
                pageable -> objectRepository.findByStatus(status, pageable),
                pageable -> objectRepository.findByStatusAndActiveTrue(status, pageable),
                size,
                page);
    }

    @Transactional(readOnly = true)
    public List<ObjectBoundary> searchByTypeAndStatus(String type, String status, UserRole userRole, int size, int page) {
        return findVisible(
                userRole,
                pageable -> objectRepository.findByTypeAndStatus(type, status, pageable),
                pageable -> objectRepository.findByTypeAndStatusAndActiveTrue(type, status, pageable),
                size,
                page);
    }

    private List<ObjectBoundary> findVisible(UserRole userRole,
                                             Function<Pageable, List<ObjectEntity>> operatorQuery,
                                             Function<Pageable, List<ObjectEntity>> endUserQuery,
                                             int size,
                                             int page) {
        Pageable pageable = PageRequest.of(page, size, Direction.ASC, "creationTimestamp", "objectID");

        List<ObjectEntity> entities = switch (userRole) {
        case END_USER -> endUserQuery.apply(pageable);
        case OPERATOR -> operatorQuery.apply(pageable);
        case ADMIN -> throw new UnauthorizedException("Only end users and operators can invoke this command");
        };

        return entities.stream().map(objectConverter::toBoundary).toList();
    }
}
