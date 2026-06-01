package com.aerosense.application;

import java.util.List;
import com.aerosense.persistence.UserRole;

public interface EnhancedObjectService extends ObjectService {
    void bindObjects(String parentSystemId, String parentObjectId, String childSystemId, String childObjectId, UserRole userRole);

    List<ObjectBoundary> getChildren(String parentSystemID, String parentObjectId, UserRole userRole, int size, int page);

    List<ObjectBoundary> getParents(String childSystemID, String childObjectId, UserRole userRole, int size, int page);
}
