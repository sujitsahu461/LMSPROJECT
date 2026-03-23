package com.library.lms.config;

import com.library.lms.service.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

/**
 * Spring Security configuration.
 *
 * Access rules:
 *   /admin/**  → ADMIN only
 *   /user/**   → USER + ADMIN
 *   /books/**  → Authenticated users (both roles)
 *   /login     → Public
 *   /css, /js  → Public (static assets)
 */
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    // ── Password Encoder ──────────────────────────────────────────────────────

    /**
     * BCrypt password encoder — industry-standard adaptive hashing.
     * Default strength factor = 10 (good balance of security and performance).
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // ── Authentication Provider ───────────────────────────────────────────────

    /**
     * Wires our custom UserDetailsService + BCrypt encoder together.
     * Spring Security uses this bean during the login authentication flow.
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    // ── Security Filter Chain ─────────────────────────────────────────────────

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // ── Authorization rules ──────────────────────────────────────────
            .authorizeHttpRequests(auth -> auth
                // Static assets — always public
                .requestMatchers("/css/**", "/js/**", "/images/**", "/favicon.ico").permitAll()
                // Login page — public
                .requestMatchers("/login", "/login?error", "/login?logout").permitAll()
                // Admin-only area
                .requestMatchers("/admin/**").hasRole("ADMIN")
                // User area accessible by both roles
                .requestMatchers("/user/**").hasAnyRole("USER", "ADMIN")
                // Books & authors listing — all authenticated users
                .requestMatchers("/books/**", "/authors/**").authenticated()
                // Issue/return — all authenticated users
                .requestMatchers("/issues/**").authenticated()
                // Everything else — must be authenticated
                .anyRequest().authenticated()
            )

            // ── Custom Login ─────────────────────────────────────────────────
            .formLogin(form -> form
                .loginPage("/login")                       // Custom login page
                .loginProcessingUrl("/login")              // Form POST target
                .usernameParameter("username")
                .passwordParameter("password")
                .defaultSuccessUrl("/dashboard", true)    // Redirect after login
                .failureUrl("/login?error=true")          // Redirect on bad creds
                .permitAll()
            )

            // ── Logout ───────────────────────────────────────────────────────
            .logout(logout -> logout
                .logoutRequestMatcher(new AntPathRequestMatcher("/logout", "POST"))
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )

            // ── Auth Provider ────────────────────────────────────────────────
            .authenticationProvider(authenticationProvider())

            // ── Session Management ───────────────────────────────────────────
            .sessionManagement(session -> session
                .maximumSessions(1)          // Prevent concurrent logins
            );

        return http.build();
    }
}
