package com.example.securitystarter.autoconfigure;

import com.example.securitystarter.config.SecurityProperties;
import com.example.securitystarter.error.ErrorResponseFactory;
import com.example.securitystarter.error.JsonAccessDeniedHandler;
import com.example.securitystarter.error.JsonAuthenticationEntryPoint;
import com.example.securitystarter.filter.JwtAuthenticationFilter;
import com.example.securitystarter.jwt.JwtTokenService;
import com.example.securitystarter.logging.AuthenticatedUserLoggingFilter;
import com.example.securitystarter.web.CurrentUserFacade;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

import java.util.List;

@AutoConfiguration
@EnableMethodSecurity
@EnableConfigurationProperties(SecurityProperties.class)
public class SecurityAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public JwtTokenService jwtTokenService(SecurityProperties securityProperties) {
        return new JwtTokenService(securityProperties);
    }

    @Bean
    @ConditionalOnMissingBean
    public ErrorResponseFactory errorResponseFactory() {
        return new ErrorResponseFactory();
    }

    @Bean
    @ConditionalOnMissingBean
    public AuthenticationEntryPoint authenticationEntryPoint(ObjectMapper objectMapper,
                                                             ErrorResponseFactory errorResponseFactory) {
        return new JsonAuthenticationEntryPoint(objectMapper, errorResponseFactory);
    }

    @Bean
    @ConditionalOnMissingBean
    public AccessDeniedHandler accessDeniedHandler(ObjectMapper objectMapper,
                                                   ErrorResponseFactory errorResponseFactory) {
        return new JsonAccessDeniedHandler(objectMapper, errorResponseFactory);
    }

    @Bean
    @ConditionalOnMissingBean
    public JwtAuthenticationFilter jwtAuthenticationFilter(JwtTokenService jwtTokenService,
                                                           SecurityProperties securityProperties) {
        return new JwtAuthenticationFilter(jwtTokenService, securityProperties);
    }

    @Bean
    @ConditionalOnMissingBean
    public AuthenticatedUserLoggingFilter authenticatedUserLoggingFilter() {
        return new AuthenticatedUserLoggingFilter();
    }

    @Bean
    @ConditionalOnMissingBean
    public CurrentUserFacade currentUserFacade() {
        return new CurrentUserFacade();
    }

    @Bean
    @Order(0)
    @ConditionalOnMissingBean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   SecurityProperties securityProperties,
                                                   JwtAuthenticationFilter jwtAuthenticationFilter,
                                                   AuthenticatedUserLoggingFilter authenticatedUserLoggingFilter,
                                                   AuthenticationEntryPoint authenticationEntryPoint,
                                                   AccessDeniedHandler accessDeniedHandler) throws Exception {

        List<AntPathRequestMatcher> publicMatchers = securityProperties.getPublicPaths().stream()
                .map(AntPathRequestMatcher::new)
                .toList();

        http
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                .authorizeHttpRequests(auth -> {
                    publicMatchers.forEach(matcher -> auth.requestMatchers(matcher).permitAll());
                    auth.requestMatchers("/api/admin/**").hasRole("ADMIN");
                    auth.anyRequest().authenticated();
                })
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterAfter(authenticatedUserLoggingFilter, JwtAuthenticationFilter.class);

        return http.build();
    }
}
