package com.aerosense.application;

import java.util.List;
import com.aerosense.persistence.UserRole;

public interface UserService {
    String SYSTEM_ID = "AEROSENSE";

    UserBoundary create(NewUserBoundary user);

    List<UserBoundary> getAll(String userSystemID, String userEmail, int size, int page);

    UserBoundary getById(String email, String systemID);

    void update(String userEmail, String systemID, UserBoundary update);

    void deleteById(String id);

    UserRole getRole(String userSystemID, String email);

    void cleanUp(String userSystemID, String userEmail);
}
