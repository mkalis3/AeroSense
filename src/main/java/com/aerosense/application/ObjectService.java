package com.aerosense.application;

import java.util.List;
import com.aerosense.persistence.UserRole;

public interface ObjectService {
    String SYSTEM_ID = "AEROSENSE";

    ObjectBoundary create(ObjectBoundary object, UserRole userRole);

    ObjectBoundary getById(String id, UserRole userRole);

    void update(String id, ObjectBoundary update, UserRole userRole);

    void deleteById(String id);

    void cleanUp(UserRole userRole);
}
