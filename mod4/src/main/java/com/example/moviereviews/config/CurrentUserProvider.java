package com.example.moviereviews.config;

import com.example.moviereviews.security.CustomUserDetails;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class CurrentUserProvider {

    public static final UUID DEFAULT_DEMO_USER_ID = UUID.fromString("11111111-1111-1111-1111-111111111111"); // alice
    private static final Logger log = LoggerFactory.getLogger(CurrentUserProvider.class);

    /**
     * Reads current user id from Spring Security context.
     */
    public UUID getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof CustomUserDetails cud) {
            return cud.getId();
        }
        log.warn("No authenticated user found in SecurityContext");
        return DEFAULT_DEMO_USER_ID;
    }
}
