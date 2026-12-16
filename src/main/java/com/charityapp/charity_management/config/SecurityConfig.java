package com.charityapp.charity_management.config;

import com.charityapp.charity_management.security.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(CustomUserDetailsService userDetailsService) {

        this.userDetailsService = userDetailsService;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {

        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {

        DaoAuthenticationProvider authProvider =
                new DaoAuthenticationProvider();

        authProvider.setUserDetailsService(userDetailsService);

        authProvider.setPasswordEncoder(passwordEncoder());

        return authProvider;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                .authorizeHttpRequests(auth -> auth

                        // PUBLIC PAGES
                        .requestMatchers(
                                "/",
                                "/register",
                                "/login",
                                "/css/**",
                                "/js/**",
                                "/images/**",
                                "/uploads/**"
                        ).permitAll()

                        // ADMIN ONLY
                        .requestMatchers("/admin/**")
                        .hasRole("ADMIN")

                        // ORGANIZATION ONLY
                        .requestMatchers(
                                "/campaign/create",
                                "/campaign/edit/**",
                                "/campaign/update/**",
                                "/campaign/delete/**",
                                "/organization/dashboard"
                        ).hasRole("ORGANIZATION")

                        // AUTHENTICATED USERS
                        .requestMatchers(
                                "/organization/register",
                                "/donate/**",
                                "/my-donations",
                                "/user/dashboard"
                        ).authenticated()

                        // EVERYTHING ELSE
                        .anyRequest().permitAll()
                )

                .formLogin(form -> form

                        .loginPage("/login")

                        // IMPORTANT:
                        // redirects users depending on role
                        .defaultSuccessUrl("/", false)

                        .permitAll()
                )

                .logout(logout -> logout

                        .logoutSuccessUrl("/login?logout")

                        .permitAll()
                );

        // CSRF protection is enabled by default:
        // Thymeleaf th:action forms include the token automatically

        return http.build();
    }
}
