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
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");
        String contextPath = request.getContextPath();

        String path = request.getRequestURI();
        if (path.equals(contextPath.concat("/api/trainees/registration")) ||
                path.equals(contextPath.concat("/api/trainers/registration")) ||
                path.startsWith(contextPath.concat("/api/login"))) {

            filterChain.doFilter(request, response);
            return;
        }

        Credentials credentials = basicAuthParser.parse(authHeader);
        log.info("txId={} [AuthenticationFilter] Auth for user={}",
                TransactionContext.getTransactionId(), credentials.username());
        userAuthenticationService.authenticateUser(credentials.username(), credentials.password());
        request.setAttribute("authenticatedUser", credentials.username());
        filterChain.doFilter(request, response);
    }
}
