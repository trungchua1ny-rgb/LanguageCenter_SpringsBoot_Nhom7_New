package com.langcenter.security;

import com.langcenter.model.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Tiện ích lấy User đang login từ SecurityContext.
 * Dùng trong mọi Controller thay cho:
 *   (User) req.getSession().getAttribute("loggedUser")
 */
public class AuthHelper {

    public static User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof User) {
            return (User) auth.getPrincipal();
        }
        return null;
    }

    public static int getCurrentUserId() {
        User u = getCurrentUser();
        return u != null ? u.getId() : 0;
    }

    public static boolean isAdmin() {
        User u = getCurrentUser();
        return u != null && "admin".equals(u.getRole());
    }

    public static boolean isStudent() {
        User u = getCurrentUser();
        return u != null && "student".equals(u.getRole());
    }
}
