package com.example.securitystarter.filter;

import com.example.securitystarter.config.SecurityProperties;
import com.example.securitystarter.jwt.JwtTokenService;
import com.example.securitystarter.principal.AuthenticatedUser;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenService jwtTokenService;
    private final SecurityProperties securityProperties;

    public JwtAuthenticationFilter(JwtTokenService jwtTokenService, SecurityProperties securityProperties) {
        this.jwtTokenService = jwtTokenService;
        this.securityProperties = securityProperties;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String headerValue = request.getHeader(securityProperties.getHeader());

        if (StringUtils.hasText(headerValue) && headerValue.startsWith(securityProperties.getTokenPrefix())) {
            String token = headerValue.substring(securityProperties.getTokenPrefix().length());
            if (SecurityContextHolder.getContext().getAuthentication() == null) {
                AuthenticatedUser authenticatedUser = jwtTokenService.toAuthenticatedUser(token);
                List<SimpleGrantedAuthority> authorities = authenticatedUser.roles().stream()
                        .map(SimpleGrantedAuthority::new)
                        .toList();

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(authenticatedUser, null, authorities);
                authentication.setDetails(authenticatedUser);
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }

        filterChain.doFilter(request, response);
    }
}
