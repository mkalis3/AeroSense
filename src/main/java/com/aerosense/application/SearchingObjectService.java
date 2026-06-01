package com.aerosense.application;

import java.util.List;

import com.aerosense.persistence.UserRole;

public interface SearchingObjectService extends EnhancedObjectService {

    List<ObjectBoundary> getAll(UserRole userRole, int size, int page);

    List<ObjectBoundary> searchByAlias(UserRole userRole, String alias, int size, int page);

    List<ObjectBoundary> searchByAliasPattern(UserRole userRole, String aliasPattern, int size, int page);

    List<ObjectBoundary> searchByType(String type, UserRole userRole, int size, int page);

    List<ObjectBoundary> searchByStatus(String status, UserRole userRole, int size, int page);

    List<ObjectBoundary> searchByTypeAndStatus(String type, String status, UserRole userRole, int size, int page);
}
