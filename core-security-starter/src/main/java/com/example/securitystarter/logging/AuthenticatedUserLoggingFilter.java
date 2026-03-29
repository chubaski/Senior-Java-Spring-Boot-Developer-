package com.example.securitystarter.logging;

import com.example.securitystarter.principal.AuthenticatedUser;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class AuthenticatedUserLoggingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(AuthenticatedUserLoggingFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            filterChain.doFilter(request, response);
        } finally {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = "anonymous";
            String roles = "[]";

            if (authentication != null && authentication.getPrincipal() instanceof AuthenticatedUser user) {
                username = user.username();
                roles = user.roles().toString();
            }

            log.info("user={} roles={} method={} path={} status={}",
                    username,
                    roles,
                    request.getMethod(),
                    request.getRequestURI(),
                    response.getStatus());
        }
    }
}
