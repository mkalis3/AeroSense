package com.aerosense.application;

import java.util.Objects;

public class UserID {
    private String systemID;
    private String email;

    public UserID() {}

    public UserID(String email) {
        this.email = email;
    }

    public UserID(String email, String systemID) {
        this.email = email;
        setSystemID(systemID);
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSystemID() {
        return systemID;
    }

    public void setSystemID(String systemID) {
        this.systemID = systemID;
    }

    @Override
    public String toString() {
        return "UserID ["
            + "email=" + email + ", "
            + "systemID=" + getSystemID()
            + "]";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof UserID other)) {
            return false;
        }
        return Objects.equals(systemID, other.systemID)
                && Objects.equals(email, other.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(systemID, email);
    }
}
