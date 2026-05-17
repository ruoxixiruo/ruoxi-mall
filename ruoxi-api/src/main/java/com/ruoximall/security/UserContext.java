package com.ruoximall.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class UserContext {

    private UserContext() {}

    public static Long getCurrentUserId() {
        return getAuth().id();
    }

    public static Integer getCurrentUserRole() {
        return getAuth().role();
    }

    public static boolean isAdmin() {
        return Integer.valueOf(1).equals(getCurrentUserRole());
    }

    private static UserPrincipal getAuth() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UserPrincipal) {
            return (UserPrincipal) auth.getPrincipal();
        }
        throw new RuntimeException("用户未登录");
    }

    public record UserPrincipal(Long id, Integer role) {
        public static UserPrincipal of(Long id, Integer role) {
            return new UserPrincipal(id, role != null ? role : 0);
        }
    }
}
