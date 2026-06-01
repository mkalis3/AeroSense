package com.aerosense.application;

import com.aerosense.persistence.UserRole;

public class UserBoundary {

    private UserID userID;
    private UserRole role;
    private String username;
    private String avatar;

    public UserBoundary(String email, String systemID, UserRole role, String username, String avatar) {
        this.userID = new UserID(email, systemID);
        this.role = role;
        this.username = username;
        this.avatar = avatar;
    }

    public UserBoundary() {
    }

    public UserID getUserID() {
        return userID;
    }

    public void setUserID(UserID userID) {
        this.userID = userID;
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

    @Override
    public String toString() {
        return "User ["
                + "userID=" + userID + ", "
                + "role=" + role + ", "
                + "username=" + username + ", "
                + "avatar=" + avatar
                + "]";
    }

}
