package com.example.Patashala.util;

import jakarta.servlet.http.HttpSession;

public class RoleChecker {
    
    public static boolean isAdmin(HttpSession session) {
        Object role = session.getAttribute("userRole");
        return role != null && "ADMIN".equals(role.toString());
    }
    
    public static boolean isLoggedIn(HttpSession session) {
        return session.getAttribute("userId") != null;
    }
}

