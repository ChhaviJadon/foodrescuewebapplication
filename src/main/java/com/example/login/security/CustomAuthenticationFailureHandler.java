package com.example.login.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Component
public class CustomAuthenticationFailureHandler implements AuthenticationFailureHandler {

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                        AuthenticationException exception) throws IOException {

        String loginType = request.getParameter("loginType");
        String redirectUrl = "ADMIN".equalsIgnoreCase(loginType) ? "/admin/login" : "/user/login";

        String message = (exception instanceof RoleMismatchException)
                ? exception.getMessage()
                : "Invalid email or password.";

        String encodedMessage = URLEncoder.encode(message, StandardCharsets.UTF_8);
        response.sendRedirect(redirectUrl + "?error=true&message=" + encodedMessage);
    }
}
