package com.aerosense.application;

public class ObjectChildIdBoundary {
    private String objectId;
    private String systemID;


    public ObjectChildIdBoundary() { }

    public ObjectChildIdBoundary(String objectID, String systemID) {
        this.objectId = objectID;
        this.systemID = systemID;
    }

    public String getObjectID() {
        return objectId;
    }

    public void setObjectID(String objectID) {
        this.objectId = objectID;
    }

    public String getSystemID() {
        return systemID;
    }

    public void setSystemID(String systemID) {
        this.systemID = systemID;
    }

    @Override
    public String toString() {
        return "ObjectChildIdBoundary [objectID=" + objectId + ", systemID=" + systemID + "]";
    }
}
