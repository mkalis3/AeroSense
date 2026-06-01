package com.aerosense.application;

public class IdWrapper {
    private String id;

    public IdWrapper() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    @Override
    public String toString() {
        return "{id:" + id + "}";
    }
}
