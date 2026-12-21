
package com.school.sms.security;

import io.jsonwebtoken.JwtException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    public JwtFilter(
            JwtUtil jwtUtil,
            UserDetailsService userDetailsService) {

        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        final String authorizationHeader =
                request.getHeader("Authorization");

        String email = null;
        String jwtToken = null;

        // Read JWT token from Authorization header
        if (authorizationHeader != null
                && authorizationHeader.startsWith("Bearer ")) {

            jwtToken = authorizationHeader.substring(7);

            try {
                email = jwtUtil.extractUsername(jwtToken);

            } catch (JwtException | IllegalArgumentException exception) {
                // Invalid or expired token
                SecurityContextHolder.clearContext();
            }
        }

        // Authenticate user if token is available
        if (email != null
                && SecurityContextHolder.getContext()
                .getAuthentication() == null) {

            try {
                UserDetails userDetails =
                        userDetailsService.loadUserByUsername(email);

                // Validate token and check whether account is enabled
                if (userDetails.isEnabled()
                        && jwtUtil.isTokenValid(jwtToken, userDetails)) {

                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    userDetails.getAuthorities()
                            );

                    authentication.setDetails(
                            new WebAuthenticationDetailsSource()
                                    .buildDetails(request)
                    );

                    SecurityContextHolder.getContext()
                            .setAuthentication(authentication);
                }

            } catch (UsernameNotFoundException exception) {
                // User no longer exists
                SecurityContextHolder.clearContext();
            }
        }

        // Continue request processing
        filterChain.doFilter(request, response);
    }
}


//JwtFilter checks this token before the request reaches the controller.
//
//Its responsibilities are:
//        1. Read the JWT token from the request header.
//        2. Extract the user's email.
//        3. Load the user from the database.
//        4. Validate the token.
//5. Set the authenticated user in Spring Security's context.