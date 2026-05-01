package com.hotel.service;

import com.hotel.model.User;

public class AuthService {
    private static User currentUser;
    private static String pendingRole;

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void setPendingRole(String role) {
        pendingRole = role;
    }

    public static String getPendingRole() {
        return pendingRole;
    }

    public static boolean isAdmin() {
        return currentUser != null && "ADMIN".equalsIgnoreCase(currentUser.getRole());
    }

    public static void logout() {
        currentUser = null;
    }
}
