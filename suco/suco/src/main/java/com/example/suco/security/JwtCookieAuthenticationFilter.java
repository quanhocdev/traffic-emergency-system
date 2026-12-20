
package com.example.suco.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtCookieAuthenticationFilter extends OncePerRequestFilter {

    private final JwtDecoder jwtDecoder;

    public JwtCookieAuthenticationFilter(JwtDecoder jwtDecoder) {
        this.jwtDecoder = jwtDecoder;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();

        return path.startsWith("/api/auth/")
                || path.equals("/admin/login")
                || path.equals("/truso/login")
                || path.startsWith("/css/")
                || path.startsWith("/js/")
                || path.startsWith("/images/")
                || path.startsWith("/uploads/")
                || path.equals("/favicon.ico")
                || path.equals("/logout");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        // Nếu đã có Authentication thì không ghi đè.
        if (SecurityContextHolder.getContext().getAuthentication() != null) {
            filterChain.doFilter(request, response);
            return;
        }

        String accessToken = getCookieValue(
                request,
                "accessToken");

        // Không có Cookie thì để các filter khác xử lý.
        if (accessToken == null || accessToken.isBlank()) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            Jwt jwt = jwtDecoder.decode(accessToken);

            // Kiểm tra issuer.
            String issuer = jwt.getClaimAsString("iss");

            if (!"suco-backend".equals(issuer)) {
                throw new IllegalArgumentException("Invalid JWT issuer");
            }

            // Chỉ chấp nhận Access Token.
            String type = jwt.getClaimAsString("type");

            if (!"ACCESS".equals(type)) {
                throw new IllegalArgumentException("Invalid token type");
            }

            String uid = jwt.getSubject();
            String role = jwt.getClaimAsString("scope");

            if (uid == null || uid.isBlank()
                    || role == null || role.isBlank()) {
                throw new IllegalArgumentException("Missing JWT claims");
            }

            // Chuyển scope=ADMIN thành ROLE_ADMIN.
            List<SimpleGrantedAuthority> authorities = List.of(
                    new SimpleGrantedAuthority("ROLE_" + role),
                    new SimpleGrantedAuthority("SCOPE_" + role));

            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                    uid,
                    null,
                    authorities);

            authentication.setDetails(
                    new WebAuthenticationDetailsSource()
                            .buildDetails(request));

            SecurityContextHolder.getContext()
                    .setAuthentication(authentication);

            System.out.println("JWT COOKIE AUTH SUCCESS");
            System.out.println("UID = " + uid);
            System.out.println("ROLE = " + role);

        } catch (JwtException | IllegalArgumentException e) {

            // Không trả 401 trực tiếp ở đây.
            // Để Spring Security và EntryPoint xử lý.
            SecurityContextHolder.clearContext();

            System.out.println(
                    "JWT COOKIE INVALID: " + e.getMessage());
        }

        filterChain.doFilter(request, response);
    }

    private String getCookieValue(
            HttpServletRequest request,
            String cookieName) {
        Cookie[] cookies = request.getCookies();

        if (cookies == null) {
            return null;
        }

        for (Cookie cookie : cookies) {
            if (cookieName.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }

        return null;
    }
}
