package com.aerosense.persistence;

public enum UserRole {
    ADMIN("ADMIN"),
    OPERATOR("OPERATOR"),
    END_USER("END_USER");

    private String role;

    private UserRole(String role) {
        this.role = role;
    }

    public String toString() {
        return this.role;
    }

    public static UserRole fromString(String role) {
        for (UserRole userRole : UserRole.values()) {
            if (userRole.role.equalsIgnoreCase(role)) {
                return userRole;
            }
        }
        throw new IllegalArgumentException("No enum constant for role: " + role);
    }

}
