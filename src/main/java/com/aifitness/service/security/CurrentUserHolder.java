package com.aifitness.service.security;

import com.aifitness.service.exception.UnauthorizedException;
import org.springframework.stereotype.Component;

/**
 * Holds the authenticated user id (from the validated JWT's {@code sub}
 * claim) for the duration of the current request thread. Set by
 * {@link JwtAuthenticationFilter} and read by controllers/services instead
 * of ever trusting a user id supplied in the request itself.
 */
@Component
public class CurrentUserHolder {

    private static final ThreadLocal<Long> CURRENT_USER_ID = new ThreadLocal<>();

    public void set(Long userId) {
        CURRENT_USER_ID.set(userId);
    }

    public Long get() {
        Long userId = CURRENT_USER_ID.get();
        if (userId == null) {
            throw new UnauthorizedException("Missing authentication context.");
        }
        return userId;
    }

    public void clear() {
        CURRENT_USER_ID.remove();
    }
}

