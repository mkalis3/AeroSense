package com.aerosense.persistence;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "id_helper")
public class IdHelperEntity {

    @Id
    private String id;

    public IdHelperEntity() {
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
