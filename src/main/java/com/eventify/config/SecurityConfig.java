package com.eventify.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/login", "/register", "/error", "/destek", "/iletisim",
                                "/css/**", "/js/**", "/images/**", "/fonts/**", "/actuator/health").permitAll()
                        .requestMatchers(HttpMethod.GET, "/events", "/events/*", "/artists/*",
                                "/api/events", "/api/events/*").permitAll()
                        .requestMatchers("/events/*/hold", "/events/*/buy", "/checkout/**", "/tickets/**", "/orders").hasRole("USER")
                        .requestMatchers("/events/*/reviews").hasRole("USER")
                        .requestMatchers("/reviews/**").hasAnyRole("USER", "ADMIN")
                        .requestMatchers("/artists/*/follow", "/follow/**", "/following", "/favorites/**",
                                "/notifications/**", "/for-you").hasRole("USER")
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/organizer/**").hasRole("ORGANIZER")
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .usernameParameter("email")
                        .defaultSuccessUrl("/", false)
                        .failureUrl("/login?error")
                        .permitAll())
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll())
                .exceptionHandling(ex -> ex.accessDeniedPage("/403"));

        return http.build();
    }
}
