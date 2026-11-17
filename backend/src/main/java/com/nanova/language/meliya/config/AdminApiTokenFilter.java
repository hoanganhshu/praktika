package com.nanova.language.meliya.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/** Temporary admin boundary until Firebase/JWT authorization is introduced. */
@Component
public class AdminApiTokenFilter extends OncePerRequestFilter {
    private final byte[] configuredToken;
    public AdminApiTokenFilter(@Value("${meliya.admin.token:}") String token) {
        this.configuredToken = token.getBytes(StandardCharsets.UTF_8);
    }
    @Override protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/api/v1/admin/");
    }
    @Override protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if (configuredToken.length == 0) {
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE, "Admin API is disabled"); return;
        }
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        byte[] provided = authorization != null && authorization.startsWith("Bearer ")
                ? authorization.substring(7).getBytes(StandardCharsets.UTF_8) : new byte[0];
        if (!MessageDigest.isEqual(configuredToken, provided)) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid admin token"); return;
        }
        chain.doFilter(request, response);
    }
}
