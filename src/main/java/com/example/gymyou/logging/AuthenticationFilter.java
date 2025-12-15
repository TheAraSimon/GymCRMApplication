package com.example.gymyou.logging;

import com.example.gymyou.service.users.BasicAuthParser;
import com.example.gymyou.service.users.Credentials;
import com.example.gymyou.service.users.UserAuthenticationService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component("authenticationFilter")
@Slf4j
@RequiredArgsConstructor
public class AuthenticationFilter extends OncePerRequestFilter {

    private final BasicAuthParser basicAuthParser;
    private final UserAuthenticationService userAuthenticationService;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String ctx = request.getContextPath();
        String uri = request.getRequestURI();

        if (uri.equals(ctx + "/api/trainees/registration")
                || uri.equals(ctx + "/api/trainers/registration")
                || uri.startsWith(ctx + "/api/login")) {
            return true;
        }

        if (uri.startsWith(ctx + "/v3/api-docs")
                || uri.startsWith(ctx + "/swagger-ui")
                || uri.equals(ctx + "/swagger-ui.html")
                || uri.startsWith(ctx + "/webjars")
                || uri.startsWith(ctx + "/swagger")) {
            return true;
        }

        if (uri.startsWith(ctx + "/api-docs")) {
            return true;
        }

        return false;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) {

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || authHeader.isBlank()) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        try {
            Credentials credentials = basicAuthParser.parse(authHeader);
            log.info("txId={} [AuthenticationFilter] Auth for user={}",
                    TransactionContext.getTransactionId(), credentials.username());
            userAuthenticationService.authenticateUser(credentials.username(), credentials.password());
            request.setAttribute("authenticatedUser", credentials.username());
            filterChain.doFilter(request, response);
        } catch (Exception ex) {
            log.warn("txId={} [AuthenticationFilter] Unauthorized request: {} {} ({})",
                    TransactionContext.getTransactionId(),
                    request.getMethod(),
                    request.getRequestURI(),
                    ex.getClass().getSimpleName());
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        }
    }
}
