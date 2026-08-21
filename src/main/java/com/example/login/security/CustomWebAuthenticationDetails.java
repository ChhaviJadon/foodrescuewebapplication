package com.example.login.security;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.web.authentication.WebAuthenticationDetails;

/**
 * Extends the default WebAuthenticationDetails to also carry the
 * "loginType" the user selected before reaching the login form
 * (ADMIN or USER), so the AuthenticationProvider can validate it.
 */
public class CustomWebAuthenticationDetails extends WebAuthenticationDetails {

    private final String loginType;

    public CustomWebAuthenticationDetails(HttpServletRequest request) {
        super(request);
        this.loginType = request.getParameter("loginType");
    }

    public String getLoginType() {
        return loginType;
    }
}
