package com.aerosense.persistence;

import java.util.Date;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "objects")
public class ObjectEntity {

    @Id
    private String objectID;

    private String systemID;
    private String type;
    private String alias;
    private String status;
    private Date creationTimestamp;
    private String email;
    private String userSystemID;
    private Boolean active;
    private Map<String, Object> objectDetails;

    private Set<String> childrenIDs = new HashSet<>();
    private Set<String> parentIDs = new HashSet<>();

    public ObjectEntity() { }

    public ObjectEntity(String objectID, String systemID, String type, String alias, String status,
                        Boolean active, Date creationTimestamp, String email, String userSystemID,
                        Map<String, Object> objectDetails) {
        this.objectID = objectID;
        this.systemID = systemID;
        this.type = type;
        this.alias = alias;
        this.status = status;
        this.active = active;
        this.creationTimestamp = creationTimestamp;
        this.email = email;
        this.userSystemID = userSystemID;
        this.objectDetails = objectDetails;
    }

    public String getObjectID() {
        return objectID;
    }

    public void setObjectID(String objectID) {
        this.objectID = objectID;
    }

    public String getSystemID() {
        return systemID;
    }

    public void setSystemID(String systemID) {
        this.systemID = systemID;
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

    public Date getCreationTimestamp() {
        return creationTimestamp;
    }

    public void setCreationTimestamp(Date creationTimestamp) {
        this.creationTimestamp = creationTimestamp;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUserSystemID() {
        return userSystemID;
    }

    public void setUserSystemID(String userSystemID) {
        this.userSystemID = userSystemID;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public Map<String, Object> getObjectDetails() {
        return objectDetails;
    }

    public void setObjectDetails(Map<String, Object> objectDetails) {
        this.objectDetails = objectDetails;
    }

    public Set<String> getChildrenIDs() {
        return childrenIDs;
    }

    public void setChildrenIDs(Set<String> childrenIDs) {
        this.childrenIDs = childrenIDs;
    }

    public Set<String> getParentIDs() {
        return parentIDs;
    }

    public void setParentIDs(Set<String> parentIDs) {
        this.parentIDs = parentIDs;
    }

    public void addChild(String childId) {
        this.childrenIDs.add(childId);
    }

    public void removeChild(String childId) {
        this.childrenIDs.remove(childId);
    }

    public void addParent(String parentId) {
        this.parentIDs.add(parentId);
    }

    public void removeParent(String parentId) {
        this.parentIDs.remove(parentId);
    }

    @Override
    public String toString() {
        return "ObjectEntity [objectID=" + objectID + ", systemID=" + systemID + ", type=" + type + ", alias=" + alias
                + ", status=" + status + ", active=" + active + ", creationTimestamp=" + creationTimestamp
                + ", email=" + email + ", userSystemID=" + userSystemID + ", objectDetails=" + objectDetails + "]";
    }
}
