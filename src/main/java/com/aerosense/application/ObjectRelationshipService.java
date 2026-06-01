package com.aerosense.application;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aerosense.persistence.ObjectEntity;
import com.aerosense.persistence.ObjectRepository;
import com.aerosense.persistence.UserRole;

@Service
public class ObjectRelationshipService {

    private final ObjectRepository objectRepository;
    private final ObjectConverter objectConverter;

    public ObjectRelationshipService(ObjectRepository objectRepository, ObjectConverter objectConverter) {
        this.objectRepository = objectRepository;
        this.objectConverter = objectConverter;
    }

    @Transactional
    public void bindObjects(String parentSystemId, String parentObjectId, String childSystemId, String childObjectId, UserRole userRole) {
        if (userRole != UserRole.OPERATOR) {
            throw new UnauthorizedException("Only operator can modify objects");
        }

        ObjectEntity parent = findBySystem(parentObjectId, parentSystemId, "Parent not found");
        ObjectEntity child = findBySystem(childObjectId, childSystemId, "Child not found");

        parent.getChildrenIDs().add(child.getObjectID());
        child.getParentIDs().add(parent.getObjectID());

        this.objectRepository.save(parent);
        this.objectRepository.save(child);
    }

    @Transactional(readOnly = true)
    public List<ObjectBoundary> getChildren(String parentSystemId, String parentObjectId, UserRole userRole, int size, int page) {
        verifyReadableRole(userRole);

        ObjectEntity parent = findBySystem(parentObjectId, parentSystemId, "Parent not found");
        if (!parent.getActive() && userRole == UserRole.END_USER) {
            throw new NotFoundException("Parent not found");
        }

        List<ObjectEntity> children = parent.getChildrenIDs().stream()
                .map(id -> this.objectRepository.findById(id).orElseThrow(
                        () -> new NotFoundException("Child with ID " + id + " not found")))
                .toList();

        return visibleSlice(children, userRole, size, page);
    }

    @Transactional(readOnly = true)
    public List<ObjectBoundary> getParents(String childSystemId, String childObjectId, UserRole userRole, int size, int page) {
        verifyReadableRole(userRole);

        ObjectEntity child = findBySystem(childObjectId, childSystemId, "Child not found");
        if (!child.getActive() && userRole == UserRole.END_USER) {
            throw new NotFoundException("Child not found");
        }

        List<ObjectEntity> parents = child.getParentIDs().stream()
                .map(id -> this.objectRepository.findById(id).orElseThrow(
                        () -> new NotFoundException("Parent with ID " + id + " not found")))
                .toList();

        return visibleSlice(parents, userRole, size, page);
    }

    private ObjectEntity findBySystem(String objectId, String systemId, String message) {
        return this.objectRepository.findById(objectId)
                .filter(object -> object.getSystemID().equals(systemId))
                .orElseThrow(() -> new NotFoundException(message));
    }

    private void verifyReadableRole(UserRole userRole) {
        if (userRole == UserRole.ADMIN) {
            throw new UnauthorizedException("Only end users and operators can invoke this command");
        }
    }

    private List<ObjectBoundary> visibleSlice(List<ObjectEntity> entities, UserRole userRole, int size, int page) {
        List<ObjectEntity> visible = userRole == UserRole.END_USER
                ? entities.stream().filter(ObjectEntity::getActive).toList()
                : entities;

        int fromIndex = Math.min(page * size, visible.size());
        int toIndex = Math.min(fromIndex + size, visible.size());

        return visible.subList(fromIndex, toIndex).stream()
                .map(objectConverter::toBoundary)
                .toList();
    }
}
