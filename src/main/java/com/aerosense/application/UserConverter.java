package com.aerosense.application;

import org.springframework.stereotype.Component;

import com.aerosense.persistence.UserEntity;

@Component
public class UserConverter {

    public UserEntity toEntity(UserBoundary userBoundary) {
        UserEntity entity = new UserEntity();
        String email = userBoundary.getUserID().getEmail();
        String systemID = userBoundary.getUserID().getSystemID();

        entity.setUserID(email);
        entity.setUserSystemID(systemID);

        entity.setRole(userBoundary.getRole());
        entity.setUsername(userBoundary.getUsername());
        entity.setAvatar(userBoundary.getAvatar());

        return entity;
    }

    public UserEntity toEntity(NewUserBoundary userBoundary, String systemID) {
        String email = userBoundary.getEmail();

        UserEntity entity = new UserEntity();
        entity.setUserID(email);
        entity.setUserSystemID(systemID);

        entity.setRole(userBoundary.getRole());
        entity.setUsername(userBoundary.getUsername());
        entity.setAvatar(userBoundary.getAvatar());

        return entity;
    }

    public UserBoundary toBoundary(UserEntity userEntity) {
        UserBoundary boundary = new UserBoundary();
        UserID userID = new UserID(userEntity.getUserID(), userEntity.getUserSystemID());

        boundary.setUserID(userID);
        boundary.setRole(userEntity.getRole());
        boundary.setUsername(userEntity.getUsername());
        boundary.setAvatar(userEntity.getAvatar());

        return boundary;
    }
}
