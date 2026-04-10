package com.campus.logistics.util;

import com.campus.logistics.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class TestJwtUtils {

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    public String generateAdminToken() {
        return jwtTokenProvider.generateToken(1L, "admin", "ADMIN");
    }

    public String generateStudentToken() {
        return jwtTokenProvider.generateToken(2L, "student", "STUDENT");
    }

    public String generateToken(Long userId, String username, String roleCode) {
        return jwtTokenProvider.generateToken(userId, username, roleCode);
    }
}
