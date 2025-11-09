package com.genie.hotel_genie_backend.config;

import com.genie.hotel_genie_backend.shared.utils.JwtUtils;
import com.genie.hotel_genie_backend.shared.utils.TokenWhitelistRedisCacheClient;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final com.genie.hotel_genie_backend.shared.utils.JwtUtils jwtUtils; // Changed to fully qualified name
    private final UserDetailsService userDetailsService;
    private final com.genie.hotel_genie_backend.shared.utils.TokenWhitelistRedisCacheClient redisCacheClient; // Changed to fully qualified name

    @Autowired
    public JwtAuthenticationFilter(com.genie.hotel_genie_backend.shared.utils.JwtUtils jwtUtils, // Changed to fully qualified name
                                   UserDetailsService userDetailsService,
                                   com.genie.hotel_genie_backend.shared.utils.TokenWhitelistRedisCacheClient redisCacheClient) { // Changed to fully qualified name
        this.jwtUtils = jwtUtils;
        this.userDetailsService = userDetailsService;
        this.redisCacheClient = redisCacheClient;

    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getServletPath();

        // Skip JWT validation for public endpoints
        if (isPublicEndpoint(path)) {
            filterChain.doFilter(request, response);
            return;
        }

        // Extract JWT token from request header
        String token = getTokenFromRequest(request);

        if (StringUtils.hasText(token)) {
            try {
                // Validate token
                if (jwtUtils.validateToken(token)) {
                    String email = jwtUtils.getUsername(token);

                    // Verify token is whitelisted in Redis
                    if (!redisCacheClient.isTokenWhitelisted(email, token)) {
                        throw new BadCredentialsException("Token is not whitelisted or has been revoked");
                    }

                    // Load user details
                    UserDetails userDetails = userDetailsService.loadUserByUsername(email);

                    // Create authentication object
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    userDetails.getAuthorities()
                            );

                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    // Set authentication in context
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            } catch (BadCredentialsException ex) {
                // Invalid or expired token — clear context and send 401
                SecurityContextHolder.clearContext();
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, ex.getMessage());
                return;
            } catch (Exception e) {
                SecurityContextHolder.clearContext();
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Authentication failed: " + e.getMessage());
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    private String getTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }

    private boolean isPublicEndpoint(String path) {
        List<String> publicEndpoints = List.of(
                "/api/auth/",
                "/api/recommendations/",
                "/api/stripe/",
                "/swagger-ui",
                "/v3/api-docs",
                "/swagger-resources",
                "/webjars"
        );

        for (String endpoint : publicEndpoints) {
            if (path.startsWith(endpoint)) {
                return true;
            }
        }
        return false;
    }
}
