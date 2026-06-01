package com.aerosense.application;

import java.util.Date;
import java.util.Map;
import java.util.Objects;

import com.aerosense.persistence.ObjectEntity;

public class ObjectBoundary {

    private ObjectID objectID;
    private String type;
    private String alias;
    private String status;
    private Boolean active;
    private Date creationTimestamp;
    private UserID createdBy;
    private Map<String, Object> objectDetails;

    public ObjectBoundary() {
    }

    public ObjectBoundary(ObjectEntity objectEntity) {
        this.objectID = new ObjectID(objectEntity.getObjectID(), objectEntity.getSystemID());
        this.type = objectEntity.getType();
        this.alias = objectEntity.getAlias();
        this.status = objectEntity.getStatus();
        this.active = objectEntity.getActive();
        this.creationTimestamp = objectEntity.getCreationTimestamp();
        this.createdBy = new UserID(objectEntity.getEmail(), objectEntity.getUserSystemID());
        this.objectDetails = objectEntity.getObjectDetails();
    }

    public ObjectBoundary(String type, String alias, String status, Boolean active,
            Date creationTimestamp, UserBoundary createdBy, Map<String, Object> objectDetails) {
        this.objectID = new ObjectID();
        this.type = type;
        this.alias = alias;
        this.status = status;
        this.active = active;
        this.creationTimestamp = creationTimestamp;
        this.createdBy = createdBy.getUserID();
        this.objectDetails = objectDetails;
    }

    public ObjectID getObjectId() {
        return objectID;
    }

    public void setObjectId(ObjectID objectId) {
        this.objectID = objectId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getAlias() {
        return alias;
    }

    public void setAlias(String alias) {
        this.alias = alias;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public Date getCreationTimestamp() {
        return creationTimestamp;
    }

    public void setCreationTimestamp(Date creationTimestamp) {
        this.creationTimestamp = creationTimestamp;
    }

    public UserID getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(UserID createdBy) {
        this.createdBy = createdBy;
    }

    public Map<String, Object> getObjectDetails() {
        return objectDetails;
    }

    public void setObjectDetails(Map<String, Object> objectDetails) {
        this.objectDetails = objectDetails;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof ObjectBoundary other)) {
            return false;
        }
        return Objects.equals(objectID, other.objectID);
    }

    @Override
    public int hashCode() {
        return Objects.hash(objectID);
    }

    @Override
    public String toString() {
        return "ObjectBoundary [objectId=" + objectID + ", type=" + type + ", alias=" + alias + ", status=" + status
                + ", active=" + active + ", creationTimestamp=" + creationTimestamp + ", createdBy=" + createdBy
                + ", objectDetails=" + objectDetails + "]";
    }

    public ObjectEntity toEntity() {

        ObjectEntity objectEntity = new ObjectEntity();
        objectEntity.setSystemID(this.objectID.getSystemID());
        objectEntity.setObjectID(this.objectID.getId());
        objectEntity.setType(this.type);
        objectEntity.setAlias(this.alias);
        objectEntity.setStatus(this.status);
        objectEntity.setActive(this.active);
        objectEntity.setCreationTimestamp(this.creationTimestamp);
        objectEntity.setEmail(this.createdBy.getEmail());
        objectEntity.setUserSystemID(this.createdBy.getSystemID());
        objectEntity.setObjectDetails(this.objectDetails);

        return objectEntity;
    }

}
