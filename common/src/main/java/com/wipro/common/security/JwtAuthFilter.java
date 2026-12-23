package com.wipro.common.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Servlet filter that validates the Bearer token on every protected request
 * and populates the Spring Security context.
 */
public class JwtAuthFilter extends OncePerRequestFilter {

    @Value("${jwt.secret:WiproCapstoneSecretKeyChangeMeInProduction0123456789}")
    private String secret;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }
        try {
            Claims claims = JwtUtil.parse(header.substring(7), secret);
            String userId = claims.getSubject();
            String email = claims.get("email", String.class);
            List<String> roles = claims.get("roles", List.class);
            if (roles == null || userId == null) {
                filterChain.doFilter(request, response);
                return;
            }
            JwtUserDetails user = new JwtUserDetails(userId, email, roles);
            var authorities = roles.stream()
                    .map(r -> "ROLE_" + r)
                    .map(SimpleGrantedAuthority::new)
                    .collect(Collectors.toList());
            var auth = new UsernamePasswordAuthenticationToken(user, null, authorities);
            auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(auth);
        } catch (Exception ex) {
            // Invalid / expired token -> leave context empty so Spring returns 401
            SecurityContextHolder.clearContext();
        }
        filterChain.doFilter(request, response);
    }

    /** Principal carrying the authenticated user identity. */
    public record JwtUserDetails(String userId, String email, List<String> roles) {
    }
}
