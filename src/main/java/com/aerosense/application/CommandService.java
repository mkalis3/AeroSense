package com.aerosense.application;

import java.util.List;
import java.util.Optional;

import com.aerosense.persistence.UserRole;

public interface CommandService {
    CommandBoundary create(CommandBoundary command, UserRole userRole, ObjectBoundary targetObject);

    List<CommandBoundary> getAll(UserRole userRole, int size, int page);

    Optional<CommandBoundary> getById(String id);

    void update(String id, CommandBoundary update);

    void deleteById(String id);

    void cleanUp(UserRole userRole);
}
