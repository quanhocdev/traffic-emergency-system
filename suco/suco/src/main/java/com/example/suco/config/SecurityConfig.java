package com.example.suco.config;

import com.example.suco.security.FirebaseFilter;
import com.example.suco.security.JwtAuthenticationEntryPoint;
import com.example.suco.service.xacthuc.LogoutService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.web.access.BearerTokenAccessDeniedHandler;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import com.example.suco.repository.RefreshTokenRepository;
import org.springframework.security.oauth2.jwt.JwtDecoder;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

        private final FirebaseFilter firebaseFilter;

        private final LogoutService logoutService;

        private final RefreshTokenRepository refreshTokenRepository;

        private final JwtDecoder jwtDecoder;

        private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

        public SecurityConfig(
                        FirebaseFilter firebaseFilter,
                        RefreshTokenRepository refreshTokenRepository,
                        JwtDecoder jwtDecoder,
                        LogoutService logoutService,
                        JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint) {

                this.firebaseFilter = firebaseFilter;
                this.refreshTokenRepository = refreshTokenRepository;
                this.jwtDecoder = jwtDecoder;
                this.logoutService = logoutService;
                this.jwtAuthenticationEntryPoint = jwtAuthenticationEntryPoint;
        }

        @Bean
        public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
                http
                                .csrf(csrf -> csrf.disable())
                                .sessionManagement(session -> session
                                                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                                .authorizeHttpRequests(auth -> auth
                                                // static
                                                .requestMatchers("/css/**", "/js/**", "/images/**", "/uploads/**",
                                                                "/favicon.ico")
                                                .permitAll()

                                                // websocket
                                                .requestMatchers("/ws-suco/**", "/ws-suco-web/**").permitAll()

                                                // auth
                                                .requestMatchers("/admin/login", "/truso/login", "/api/auth/**",
                                                                "/logout")
                                                .permitAll()

                                                // public map
                                                .requestMatchers("/api/su-co/map", "/api/sos/map").permitAll()

                                                // admin
                                                .requestMatchers("/admin/**")
                                                .hasAnyAuthority("ROLE_ADMIN", "SCOPE_ADMIN")

                                                // api admin
                                                .requestMatchers("/api/admin/**", "/api/goi/**")
                                                .hasAnyAuthority("ROLE_ADMIN", "SCOPE_ADMIN")

                                                // tru so
                                                .requestMatchers("/truso/**")
                                                .hasAnyAuthority("ROLE_TRUSO", "SCOPE_TRUSO")

                                                // user api (Bao gồm cả /api/tru-so/** và /api/camera/**)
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

                                // ❌ TẠM THỜI BỎ HOẶC CƠ CẤU LẠI .oauth2ResourceServer NẾU KHÔNG DÙNG JWT NỘI BỘ
                                // CHO APP
                                // Thay vào đó, toàn bộ việc xác thực request có gắn Token/Cookie sẽ do
                                // FirebaseFilter xử lý trọn gói.

                                .exceptionHandling(ex -> ex
                                                .authenticationEntryPoint(jwtAuthenticationEntryPoint)
                                                .accessDeniedHandler(new BearerTokenAccessDeniedHandler()))

                                .logout(logout -> logout
                                                .logoutUrl("/logout")
                                                .clearAuthentication(true)
                                                .deleteCookies("accessToken", "refreshToken")
                                                .permitAll()
                                                .logoutSuccessHandler((request, response, authentication) -> {
                                                        // Giữ nguyên logic xử lý logout của bạn ở đây...
                                                        response.setStatus(200);
                                                        response.setContentType("application/json");
                                                        response.getWriter().write("{\"message\":\"Logout success\"}");
                                                }));

                // Đảm bảo FirebaseFilter đứng trước bộ lọc xác thực mặc định
                http.addFilterBefore(firebaseFilter, UsernamePasswordAuthenticationFilter.class);

                return http.build();
        }

        @Bean
        public JwtAuthenticationConverter jwtAuthenticationConverter() {

                JwtGrantedAuthoritiesConverter scopeConverter = new JwtGrantedAuthoritiesConverter();

                scopeConverter.setAuthoritiesClaimName(
                                "scope");

                scopeConverter.setAuthorityPrefix(
                                "SCOPE_");

                JwtGrantedAuthoritiesConverter roleConverter = new JwtGrantedAuthoritiesConverter();

                roleConverter.setAuthoritiesClaimName(
                                "scope");

                roleConverter.setAuthorityPrefix(
                                "ROLE_");

                JwtAuthenticationConverter converter = new JwtAuthenticationConverter();

                converter.setJwtGrantedAuthoritiesConverter(jwt -> {

                        var authorities = scopeConverter.convert(jwt);

                        authorities.addAll(
                                        roleConverter.convert(jwt));

                        return authorities;
                });

                return converter;
        }
}