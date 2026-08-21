package com.example.login.Config;

import com.example.login.security.CustomAuthenticationFailureHandler;
import com.example.login.security.CustomWebAuthenticationDetailsSource;
import com.example.login.security.RoleValidatingAuthenticationProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.context.annotation.Bean;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private RoleValidatingAuthenticationProvider roleValidatingAuthenticationProvider;

    @Autowired
    private CustomWebAuthenticationDetailsSource customWebAuthenticationDetailsSource;

    @Autowired
    private AuthenticationSuccessHandler customSuccessHandler;

    @Autowired
    private CustomAuthenticationFailureHandler customFailureHandler;

    // 🆕 passwordEncoder() bean REMOVED from here — now lives in PasswordEncoderConfig.
    // This breaks the circular dependency (SecurityConfig no longer needs to be
    // fully constructed for PasswordEncoder to exist).

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authenticationProvider(roleValidatingAuthenticationProvider)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/", "/role-select",
                                "/user/login", "/user/register",
                                "/admin/login", "/admin/register",
                                "/css/**", "/js/**", "/images/**", "/fragments/**"
                        ).permitAll()

                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/user/**").authenticated()

                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/role-select")
                        .loginProcessingUrl("/perform_login")
                        .usernameParameter("email")
                        .authenticationDetailsSource(customWebAuthenticationDetailsSource)
                        .successHandler(customSuccessHandler)
                        .failureHandler(customFailureHandler)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/")
                        .permitAll()
                );

        return http.build();
    }
}