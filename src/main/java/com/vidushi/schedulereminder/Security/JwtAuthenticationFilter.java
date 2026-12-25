
package com.vidushi.schedulereminder.Security;

import com.vidushi.schedulereminder.Module.User;
import com.vidushi.schedulereminder.Repository.UserRepository;
import com.vidushi.schedulereminder.Service.JWTService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JWTService service;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(
            JWTService service,
            UserRepository userRepository
    ) {
        this.service = service;
        this.userRepository = userRepository;
    }

    // Skip JWT validation for public authentication endpoints.
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {

        String path = request.getServletPath();

        return request.getMethod().equals("POST") &&
                (path.equals("/auth/register") ||
                        path.equals("/auth/login"));
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {

            String token = authHeader.substring(7);

            try {
                Claims claims = service.extractClaims(token);

                Long userId = service.extractUserId(claims);

                // Fetch the latest user information from the database.
                User user = userRepository.findById(userId)
                        .orElse(null);

                // Reject deleted or disabled accounts.
                if (user == null || !user.isEnabled()) {
                    rejectRequest(response,
                            "Account is disabled or does not exist");
                    return;
                }

                // Use the current database role.
                Authentication authentication =
                        new UsernamePasswordAuthenticationToken(
                                userId,
                                null,
                                List.of(
                                        new SimpleGrantedAuthority(
                                                "ROLE_" + user.getRole().name()
                                        )
                                )
                        );

                if (SecurityContextHolder.getContext()
                        .getAuthentication() == null) {

                    SecurityContextHolder.getContext()
                            .setAuthentication(authentication);
                }

            } catch (JwtException | IllegalArgumentException e) {

                SecurityContextHolder.clearContext();

                rejectRequest(response,
                        "Invalid or expired JWT token");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    private void rejectRequest(
            HttpServletResponse response,
            String message
    ) throws IOException {

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");

        response.getWriter().write(
                "{\"error\":\"" + message + "\"}"
        );
    }
}
