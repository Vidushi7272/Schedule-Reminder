package com.vidushi.schedulereminder.Security;

import com.vidushi.schedulereminder.Module.Role;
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

    public JwtAuthenticationFilter(JWTService service) {
        this.service = service;
    }

    //OncePerRequestFilter - helps us create a filter that runs once per request dispatch, rather than being invoked repeatedly during the same dispatch.
    //we're telling Spring that this class will intercept HTTP requests as part of the filter chain.
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
    //doFilterInternal - is the core method where you write your custom request-interception logic inside a filter
        //HttpServletRequest request - Represents the incoming HTTP request
        String AuthHeader= request.getHeader("Authorization");
        if (AuthHeader != null && AuthHeader.startsWith("Bearer ")) {
            String token = AuthHeader.substring(7);
            try {
                Claims claims = service.extractClaims(token);
                Long userId = service.extractUserId(claims);
                Role role = service.extractRole(claims);
                Authentication authentication = new UsernamePasswordAuthenticationToken(userId, null, List.of(new SimpleGrantedAuthority("Role_"+role.name())));
                SecurityContextHolder.getContext().setAuthentication(authentication);
                //SecurityContextHolder - Accesses the current security context
                //getContext() - Retrieves the current SecurityContext
                //setAuthentication() - Stores our Authentication object in it
            } catch (JwtException | IllegalArgumentException e) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                //SC_UNAUTHORIZED - A predefined constant representing HTTP 401
                return;
            }
        }
        filterChain.doFilter(request, response);
        //filterChain.doFilter(request, response); - I've finished processing this request. Pass it to the next filter in the chain
}
}
