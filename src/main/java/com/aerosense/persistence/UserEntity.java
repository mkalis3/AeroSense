package com.aerosense.persistence;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "users")
public class UserEntity {

    @Id
    private String id;

    private String email;
    private String systemID;
    private UserRole role;
    private String username;
    private String avatar;

    public UserEntity() {}

    public UserEntity(String email, String systemID, UserRole role, String username, String avatar) {
        this.id = email + "|" + systemID;
        this.email = email;
        this.systemID = systemID;
        this.role = role;
        this.username = username;
        this.avatar = avatar;
    }

    public String getId() {
        return id;
    }

    public void setId(String email, String systemID) {
        this.id = email + "|" + systemID;
        this.email = email;
        this.systemID = systemID;
    }

    public String getUserID() {
        return email;
    }

    public void setUserID(String email) {
        this.email = email;
        updateId();
    }

    public String getUserSystemID() {
        return systemID;
    }

    public void setUserSystemID(String systemID) {
        this.systemID = systemID;
        updateId();
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    private void updateId() {
        if (this.email != null && this.systemID != null) {
            this.id = this.email + "|" + this.systemID;
        }
    }
}
