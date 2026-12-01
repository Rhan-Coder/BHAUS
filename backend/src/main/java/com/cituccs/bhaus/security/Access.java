package com.cituccs.bhaus.security;

import com.cituccs.bhaus.exception.ApiException;
import org.springframework.http.HttpStatus;

public final class Access {
    private Access() {}

    public static boolean isAdmin(String role) { return "ADMIN".equals(role); }

    public static void requireAdmin(String role) {
        if (!isAdmin(role)) throw new ApiException(HttpStatus.FORBIDDEN, "Not allowed");
    }

    public static void requireTenant(String role) {
        if (!"TENANT".equals(role)) throw new ApiException(HttpStatus.FORBIDDEN, "Not allowed");
    }

    public static boolean blank(String s) { return s == null || s.isBlank(); }
}
