package com.aerosense.application;

import java.util.Objects;

public class ObjectID {
    private String id;
    private String systemID;

    public ObjectID() { }

    public ObjectID(String id) {
        this.id = id;
    }

    public ObjectID(String id, String systemID) {
        this.id = id;
        this.systemID = systemID;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSystemID() {
        return systemID;
    }

    public void setSystemID(String systemID) {
        this.systemID = systemID;
    }


    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof ObjectID other)) {
            return false;
        }
        return Objects.equals(id, other.id)
                && Objects.equals(systemID, other.systemID);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, systemID);
    }

    @Override
    public String toString() {
        return "objectID ["
            + "id=" + id + ", "
            + "systemID=" + getSystemID()
            + "]";
    }
}
