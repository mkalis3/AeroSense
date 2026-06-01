package com.aerosense.application;

import java.util.HashSet;

import org.springframework.stereotype.Component;

import com.aerosense.persistence.ObjectEntity;

@Component
public class ObjectConverter {

    public ObjectBoundary toBoundary(ObjectEntity entity) {
        if (entity == null) {
            return null;
        }

        ObjectBoundary boundary = new ObjectBoundary();
        boundary.setObjectId(new ObjectID(entity.getObjectID(), entity.getSystemID()));
        boundary.setType(entity.getType());
        boundary.setAlias(entity.getAlias());
        boundary.setCreatedBy(new UserID(entity.getEmail(), entity.getUserSystemID()));
        boundary.setActive(entity.getActive());
        boundary.setStatus(entity.getStatus());
        boundary.setCreationTimestamp(entity.getCreationTimestamp());
        boundary.setObjectDetails(entity.getObjectDetails());

        return boundary;
    }

    public ObjectEntity toEntity(ObjectBoundary boundary) {
        if (boundary == null) {
            return null;
        }

        ObjectEntity entity = new ObjectEntity();
        entity.setObjectID(boundary.getObjectId().getId());
        entity.setSystemID(boundary.getObjectId().getSystemID());
        entity.setType(boundary.getType());
        entity.setAlias(boundary.getAlias());
        entity.setStatus(boundary.getStatus());
        entity.setCreationTimestamp(boundary.getCreationTimestamp());
        entity.setUserSystemID(boundary.getCreatedBy().getSystemID());
        entity.setEmail(boundary.getCreatedBy().getEmail());
        entity.setActive(boundary.getActive());
        entity.setObjectDetails(boundary.getObjectDetails());

        entity.setChildrenIDs(new HashSet<>());
        entity.setParentIDs(new HashSet<>());

        return entity;
    }
}
