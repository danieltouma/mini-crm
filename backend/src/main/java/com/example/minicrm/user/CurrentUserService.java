package com.example.minicrm.user;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class CurrentUserService {

    private final UserAccountRepository userRepo;

    public CurrentUserService(UserAccountRepository userRepo) {
        this.userRepo = userRepo;
    }

    public UserAccount getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new IllegalStateException("No authenticated user in context");
        }

        String username = auth.getName();
        return userRepo.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("Logged in user not found: " + username));
    }
}