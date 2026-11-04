
package com.example.suco.config;

import com.example.suco.security.FirebaseFilter;
import com.example.suco.security.JwtAuthenticationEntryPoint;
import com.example.suco.security.JwtCookieAuthenticationFilter;
import com.example.suco.service.xacthuc.LogoutService;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.access.AccessDeniedHandlerImpl;
import org.springframework.security.web.access.intercept.AuthorizationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

        private final FirebaseFilter firebaseFilter;
        private final JwtCookieAuthenticationFilter jwtCookieAuthenticationFilter;
        private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

        public SecurityConfig(
                        FirebaseFilter firebaseFilter,
                        JwtCookieAuthenticationFilter jwtCookieAuthenticationFilter,
                        JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint) {

                this.firebaseFilter = firebaseFilter;
                this.jwtCookieAuthenticationFilter = jwtCookieAuthenticationFilter;
                this.jwtAuthenticationEntryPoint = jwtAuthenticationEntryPoint;
        }

        /**
         * Tắt đăng ký FirebaseFilter trực tiếp vào Servlet Container.
         * Filter vẫn được sử dụng trong Spring Security Filter Chain.
         */
        @Bean
        public FilterRegistrationBean<FirebaseFilter> firebaseFilterRegistration() {

                FilterRegistrationBean<FirebaseFilter> registration = new FilterRegistrationBean<>();

                registration.setFilter(firebaseFilter);
                registration.setEnabled(false);

                return registration;
        }

        /**
         * Tắt đăng ký JwtCookieAuthenticationFilter trực tiếp vào Servlet Container.
         * Filter vẫn được sử dụng trong Spring Security Filter Chain.
         */
        @Bean
        public FilterRegistrationBean<JwtCookieAuthenticationFilter> jwtCookieFilterRegistration() {

                FilterRegistrationBean<JwtCookieAuthenticationFilter> registration = new FilterRegistrationBean<>();

                registration.setFilter(jwtCookieAuthenticationFilter);
                registration.setEnabled(false);

                return registration;
        }

        @Bean
        public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

                http
                                .csrf(csrf -> csrf.disable())

                                .sessionManagement(session -> session
                                                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                                .authorizeHttpRequests(auth -> auth

                                                // Static resources
                                                .requestMatchers(
                                                                "/css/**",
                                                                "/js/**",
                                                                "/images/**",
                                                                "/uploads/**",
                                                                "/favicon.ico")
                                                .permitAll()

                                                // WebSocket
                                                .requestMatchers(
                                                                "/ws-suco/**",
                                                                "/ws-suco-web/**")
                                                .permitAll()

                                                // Authentication
                                                .requestMatchers(
                                                                "/admin/login",
                                                                "/truso/login",
                                                                "/api/auth/**",
                                                                "/logout")
                                                .permitAll()

                                                // Public map
                                                .requestMatchers(
                                                                "/api/su-co/map",
                                                                "/api/sos/map")
                                                .permitAll()

                                                // Admin
                                                .requestMatchers("/admin/**")
                                                .hasAnyAuthority("ROLE_ADMIN", "SCOPE_ADMIN")

                                                // Admin APIs
                                                .requestMatchers(
                                                                "/api/admin/**",
                                                                "/api/goi/**")
                                                .hasAnyAuthority("ROLE_ADMIN", "SCOPE_ADMIN")

                                                // Tru so
                                                .requestMatchers("/truso/**")
                                                .hasAnyAuthority("ROLE_TRUSO", "SCOPE_TRUSO")

                                                // Authenticated user APIs
                                                .requestMatchers(
                                                                "/api/map/**",
                                                                "/api/qua/**",
                                                                "/api/su-co/**",
                                                                "/api/sos/**",
                                                                "/api/doi-tien/**",
                                                                "/api/quyen-gop/**",
                                                                "/api/tru-so/**",
                                                                "/api/camera/**")
                                                .authenticated()

                                                .anyRequest().authenticated())

                                .exceptionHandling(ex -> ex
                                                .authenticationEntryPoint(jwtAuthenticationEntryPoint)
                                                .accessDeniedHandler((request, response, exception) -> {
                                                        response.sendError(403, "Access Denied");
                                                }))

                                .logout(logout -> logout
                                                .logoutUrl("/logout")
                                                .clearAuthentication(true)
                                                .deleteCookies("accessToken", "refreshToken")
                                                .permitAll()
                                                .logoutSuccessHandler((request, response, authentication) -> {
                                                        response.setStatus(200);
                                                        response.setContentType("application/json;charset=UTF-8");
                                                        response.getWriter().write(
                                                                        "{\"message\":\"Logout success\"}");
                                                }));

                // JWT Cookie filter chạy trước Firebase filter.
                http.addFilterBefore(
                                jwtCookieAuthenticationFilter,
                                UsernamePasswordAuthenticationFilter.class);

                // Firebase filter xử lý Bearer token cho Android.
                http.addFilterAfter(
                                firebaseFilter,
                                JwtCookieAuthenticationFilter.class);

                return http.build();
        }

        @Bean
        public JwtAuthenticationConverter jwtAuthenticationConverter() {

                JwtGrantedAuthoritiesConverter scopeConverter = new JwtGrantedAuthoritiesConverter();

                scopeConverter.setAuthoritiesClaimName("scope");
                scopeConverter.setAuthorityPrefix("SCOPE_");

                JwtGrantedAuthoritiesConverter roleConverter = new JwtGrantedAuthoritiesConverter();

                roleConverter.setAuthoritiesClaimName("scope");
                roleConverter.setAuthorityPrefix("ROLE_");

                JwtAuthenticationConverter converter = new JwtAuthenticationConverter();

                converter.setJwtGrantedAuthoritiesConverter(jwt -> {

                        var authorities = scopeConverter.convert(jwt);

                        authorities.addAll(roleConverter.convert(jwt));

                        return authorities;
                });

                return converter;
        }
}
