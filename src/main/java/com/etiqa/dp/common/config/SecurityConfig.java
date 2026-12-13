package com.etiqa.dp.common.config;

import com.etiqa.dp.common.security.AppUserDetails;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Layer 1 of authorization (URL rules). Layer 2 (ownership) lives in the services via CurrentUser.
 * Add a new rule here ONLY through a PR that Omar reviews.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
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
            .logout(logout -> logout.logoutSuccessUrl("/login?logout").permitAll())
            .exceptionHandling(ex -> ex.accessDeniedPage("/error/403"));
        return http.build();
    }
}
