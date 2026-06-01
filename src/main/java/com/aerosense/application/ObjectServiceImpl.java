package com.aerosense.application;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aerosense.persistence.ObjectEntity;
import com.aerosense.persistence.ObjectRepository;
import com.aerosense.persistence.UserRole;

@Service
public class ObjectServiceImpl implements ObjectMessageService {

    private final ObjectRepository objectRepository;
    private final ObjectConverter objectConverter;
    private final ObjectSearchService objectSearchService;
    private final ObjectRelationshipService objectRelationshipService;
    private final ObjectMessagePublisher objectMessagePublisher;
    private String springApplicationName;

    public ObjectServiceImpl(ObjectRepository objectRepository,
                             ObjectConverter objectConverter,
                             ObjectSearchService objectSearchService,
                             ObjectRelationshipService objectRelationshipService,
                             ObjectMessagePublisher objectMessagePublisher) {
        this.objectRepository = objectRepository;
        this.objectConverter = objectConverter;
        this.objectSearchService = objectSearchService;
        this.objectRelationshipService = objectRelationshipService;
        this.objectMessagePublisher = objectMessagePublisher;
    }

    @Value("${spring.application.name:aerosense}")
    public void setSpringApplicationName(String springApplicationName) {
        this.springApplicationName = springApplicationName;
    }

    @Override
    @Transactional
    public ObjectBoundary create(ObjectBoundary object, UserRole userRole) {
        if (userRole != UserRole.OPERATOR) {
            throw new UnauthorizedException("Only operators can create objects");
        }

        String generatedId = UUID.randomUUID().toString();
        object.setObjectId(new ObjectID(generatedId, springApplicationName));
        object.setCreationTimestamp(new Date());

        if (object.getActive() == null) {
            object.setActive(false);
        }
        if (object.getAlias() == null || object.getAlias().isBlank()) {
            throw new BadRequestException("Missing alias");
        }
        if (object.getCreatedBy() == null) {
            object.setCreatedBy(new UserID("None"));
        }
        if (object.getObjectDetails() == null) {
            object.setObjectDetails(new HashMap<>());
        }
        if (object.getType() == null || object.getType().isBlank()) {
            throw new BadRequestException("Missing type");
        }
        if (object.getStatus() == null || object.getStatus().isBlank()) {
            throw new BadRequestException("Missing status");
        }

        ObjectEntity entity = this.objectConverter.toEntity(object);
        entity.setObjectID(generatedId);
        entity.setSystemID(springApplicationName);
        return this.objectConverter.toBoundary(this.objectRepository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ObjectBoundary> getAll(UserRole userRole, int size, int page) {
        return objectSearchService.getAll(userRole, size, page);
    }

    @Override
    @Transactional(readOnly = true)
    public ObjectBoundary getById(String id, UserRole userRole) {
        if (userRole == UserRole.ADMIN) {
            throw new UnauthorizedException("Only end users and operators can invoke this command");
        }

        ObjectBoundary object = this.objectRepository.findById(id)
                .map(objectConverter::toBoundary)
                .orElseThrow(() -> new NotFoundException("Could not find object with ID: " + id));

        if (!object.getActive() && userRole == UserRole.END_USER) {
            throw new NotFoundException("Could not find object with ID: " + id);
        }

        return object;
    }

    @Override
    @Transactional
    public void update(String id, ObjectBoundary update, UserRole userRole) {
        if (userRole != UserRole.OPERATOR) {
            throw new UnauthorizedException("Only operator can modify objects");
        }

        ObjectEntity entity = this.objectRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Could not find object with ID: " + id));

        if (update.getCreatedBy() != null || update.getCreationTimestamp() != null || update.getObjectId() != null) {
            throw new UnauthorizedException("Cannot update immutable fields");
        }

        update.setObjectId(new ObjectID(entity.getObjectID(), entity.getSystemID()));
        objectMessagePublisher.publishUpdate(update);
    }

    @Override
    @Transactional
    public void deleteById(String id) {
        this.objectRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void cleanUp(UserRole userRole) {
        if (userRole != UserRole.ADMIN) {
            throw new UnauthorizedException("Only admin can delete all objects");
        }
        this.objectRepository.deleteAll();
    }

    @Override
    public void bindObjects(String parentSystemId, String parentObjectId, String childSystemId, String childObjectId, UserRole userRole) {
        objectRelationshipService.bindObjects(parentSystemId, parentObjectId, childSystemId, childObjectId, userRole);
    }

    @Override
    public List<ObjectBoundary> getChildren(String parentSystemId, String parentObjectId, UserRole userRole, int size, int page) {
        return objectRelationshipService.getChildren(parentSystemId, parentObjectId, userRole, size, page);
    }

    @Override
    public List<ObjectBoundary> getParents(String childSystemId, String childObjectId, UserRole userRole, int size, int page) {
        return objectRelationshipService.getParents(childSystemId, childObjectId, userRole, size, page);
    }

    @Override
    public List<ObjectBoundary> searchByAlias(UserRole userRole, String alias, int size, int page) {
        return objectSearchService.searchByAlias(userRole, alias, size, page);
    }

    @Override
    public List<ObjectBoundary> searchByAliasPattern(UserRole userRole, String pattern, int size, int page) {
        return objectSearchService.searchByAliasPattern(userRole, pattern, size, page);
    }

    @Override
    public List<ObjectBoundary> searchByType(String type, UserRole userRole, int size, int page) {
        return objectSearchService.searchByType(type, userRole, size, page);
    }

    @Override
    public List<ObjectBoundary> searchByStatus(String status, UserRole userRole, int size, int page) {
        return objectSearchService.searchByStatus(status, userRole, size, page);
    }

    @Override
    public List<ObjectBoundary> searchByTypeAndStatus(String type, String status, UserRole userRole, int size, int page) {
        return objectSearchService.searchByTypeAndStatus(type, status, userRole, size, page);
    }

    @Override
    public ObjectBoundary sendMessage(ObjectBoundary message) {
        return objectMessagePublisher.sendMessage(message);
    }
}
