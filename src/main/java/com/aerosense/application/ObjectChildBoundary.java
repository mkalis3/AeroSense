package com.aerosense.application;

public class ObjectChildBoundary {
    private ObjectChildIdBoundary childId;

    public ObjectChildBoundary() { }

    public ObjectChildBoundary(ObjectChildIdBoundary childId) {
        this.childId = childId;
    }

    public ObjectChildIdBoundary getChildId() {
        return childId;
    }

    public void setChildId(ObjectChildIdBoundary childId) {
        this.childId = childId;
    }

    @Override
    public String toString() {
        return "ObjectChildBoundary [childID=" + childId + "]";
    }

}
