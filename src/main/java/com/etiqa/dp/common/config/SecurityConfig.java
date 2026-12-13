package com.etiqa.dp.common.config;

import com.etiqa.dp.audit.AuditService;
import com.etiqa.dp.common.security.AppUserDetails;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.session.HttpSessionEventPublisher;

/**
 * Layer 1 of authorization (URL rules). Layer 2 (ownership) lives in the services via CurrentUser.
 * Add a new rule here ONLY through a PR that Omar reviews.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    /** Tracks open sessions, so deactivating a user can end the sessions they already have (UserService). */
    @Bean
    SessionRegistry sessionRegistry() { return new SessionRegistryImpl(); }

    @Bean
    HttpSessionEventPublisher httpSessionEventPublisher() { return new HttpSessionEventPublisher(); }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http, SessionRegistry sessionRegistry, AuditService audit) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/login", "/register", "/styleguide",
                                 "/css/**", "/js/**", "/img/**", "/error", "/error/**").permitAll()
                .requestMatchers("/customer/**").hasRole("CUSTOMER")
                // read-only pages that Admin may also open (PG-42, PG-43): keep BEFORE the general officer rule
                .requestMatchers("/officer/approvals/history", "/officer/reconciliation").hasAnyRole("OFFICER", "ADMIN")
                .requestMatchers("/officer/**").hasRole("OFFICER")
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginPage("/login")
                .successHandler((request, response, authentication) -> {
                    AppUserDetails user = (AppUserDetails) authentication.getPrincipal();
                    audit.log(user.getId(), "LOGGED_IN", "User", user.getId(), null);
                    String target = switch (user.getRole()) {
                        case CUSTOMER -> "/customer/home";
                        case OFFICER -> "/officer/home";
                        case ADMIN -> "/admin/home";
                    };
                    response.sendRedirect(request.getContextPath() + target);
                })
                .failureHandler((request, response, exception) -> {
                    String q = exception instanceof DisabledException ? "inactive" : "error";
                    response.sendRedirect(request.getContextPath() + "/login?" + q);
                })
                .permitAll())
            .sessionManagement(session -> session
                .maximumSessions(-1)                    // unlimited, but registered so they can be expired
                .sessionRegistry(sessionRegistry)
                .expiredUrl("/login?inactive"))
            .logout(logout -> logout.logoutSuccessUrl("/login?logout").permitAll())
            .exceptionHandling(ex -> ex.accessDeniedPage("/error/403"));
        return http.build();
    }
}
