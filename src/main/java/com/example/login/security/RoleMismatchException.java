package com.example.login.security;

import org.springframework.security.core.AuthenticationException;

/**
 * Thrown when credentials are valid but the account's actual role
 * does not match the role expected by the login page used (Admin vs User).
 */
public class RoleMismatchException extends AuthenticationException {
    public RoleMismatchException(String message) {
        super(message);
    }
}
