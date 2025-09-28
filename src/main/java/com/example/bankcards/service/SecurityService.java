package com.example.bankcards.service;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import com.example.bankcards.security.JwtUser;

@Service
public class SecurityService {

    public Long getCurrentUserId() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof JwtUser) {
            return ((JwtUser) principal).getId();
        }
        throw new IllegalStateException("User not authenticated or wrong principal type");
    }

}
