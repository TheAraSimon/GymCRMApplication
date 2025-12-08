package com.example.gymyou.logging;

import com.example.gymyou.service.users.BasicAuthParser;
import com.example.gymyou.service.users.Credentials;
import com.example.gymyou.service.users.UserAuthenticationService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component("authenticationFilter")
@Slf4j
@RequiredArgsConstructor
public class AuthenticationFilter extends OncePerRequestFilter {

    private final BasicAuthParser basicAuthParser;
    private final UserAuthenticationService userAuthenticationService;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();

        return path.startsWith("/h2-console") ||
                path.equals("/api/trainees/registration") ||
                path.equals("/api/trainers/registration") ||
                path.startsWith("/api/login") ||
                path.startsWith("/actuator/health") ||
                path.startsWith("/actuator/metrics") ||
                path.startsWith("/actuator/prometheus");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        Credentials credentials = basicAuthParser.parse(authHeader);
        log.info("txId={} [AuthenticationFilter] Auth for user={}",
                TransactionContext.getTransactionId(), credentials.username());
        userAuthenticationService.authenticateUser(credentials.username(), credentials.password());
        request.setAttribute("authenticatedUser", credentials.username());
        filterChain.doFilter(request, response);
    }
}
