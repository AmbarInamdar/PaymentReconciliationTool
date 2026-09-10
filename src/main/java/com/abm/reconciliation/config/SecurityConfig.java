package com.abm.reconciliation.config;

import com.abm.reconciliation.service.AuditLogService;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;

import org.springframework.security.core.Authentication;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;

import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;

@Configuration
public class SecurityConfig {

    private final AuditLogService auditLogService;


    public SecurityConfig(
            AuditLogService auditLogService) {

        this.auditLogService =
                auditLogService;
    }


    @Bean
    public PasswordEncoder passwordEncoder() {

        return new BCryptPasswordEncoder();
    }


    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http

                // =====================================================
                // Authorization
                // =====================================================

                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                "/login",
                                "/css/**",
                                "/js/**",
                                "/images/**"
                        ).permitAll()

                        .requestMatchers(
                                "/dashboard",
                                "/upload",
                                "/download-report",
                                "/audit-logs"
                        ).authenticated()

                        .anyRequest().authenticated()
                )


                // =====================================================
                // Login
                // =====================================================

                .formLogin(form -> form

                        .loginPage("/login")

                        .successHandler(
                                authenticationSuccessHandler()
                        )

                        .permitAll()
                )


                // =====================================================
                // Logout
                // =====================================================

                .logout(logout -> logout

                        .logoutUrl("/logout")

                        .logoutSuccessHandler(
                                logoutSuccessHandler()
                        )

                        .invalidateHttpSession(true)

                        .deleteCookies("JSESSIONID")

                        .permitAll()
                );


        return http.build();
    }


    // =============================================================
    // Login Audit
    // =============================================================

    @Bean
    public AuthenticationSuccessHandler
    authenticationSuccessHandler() {

        return (
                request,
                response,
                authentication
        ) -> {

            String username =
                    authentication.getName();

            auditLogService.log(
                    username,
                    "LOGIN",
                    "User logged in successfully."
            );

            response.sendRedirect(
                    request.getContextPath()
                            + "/dashboard"
            );
        };
    }


    // =============================================================
    // Logout Audit
    // =============================================================

    @Bean
    public LogoutSuccessHandler
    logoutSuccessHandler() {

        return (
                request,
                response,
                authentication
        ) -> {

            String username =
                    "UNKNOWN";

            if (authentication != null) {

                username =
                        authentication.getName();
            }

            auditLogService.log(
                    username,
                    "LOGOUT",
                    "User logged out."
            );

            response.sendRedirect(
                    request.getContextPath()
                            + "/login?logout"
            );
        };
    }
}