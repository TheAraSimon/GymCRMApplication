package com.example.gymyou.security;

import com.example.gymyou.logging.TransactionContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component("authenticationFilter")
@Slf4j
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final TokenBlacklistService tokenBlacklistService;
    private final UserDetailsService userDetailsService;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();

        return path.startsWith("/h2-console") ||
                path.equals("/api/trainees/registration") ||
                path.equals("/api/trainers/registration") ||
                path.equals("/api/login") ||
                path.startsWith("/actuator/health") ||
                path.startsWith("/actuator/metrics") ||
                path.startsWith("/actuator/prometheus") ||
                path.startsWith("/v3/api-docs") ||
                path.startsWith("/swagger-ui") ||
                path.equals("/swagger-ui.html") ||
                path.startsWith("/webjars") ||
                path.startsWith("/swagger") ||
                path.startsWith("/api-docs") ||
                path.startsWith("/internal/auth");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) {

        String txId = TransactionContext.getOrCreateTransactionId();

        try {
            String authorizationHeader = request.getHeader("Authorization");
            String token = jwtService.extractToken(authorizationHeader);

            if (token == null || token.isBlank()) {
                log.info("txId={} [JwtAuthenticationFilter] No Bearer token, passing through", txId);
                filterChain.doFilter(request, response);
                return;
            }

            if (tokenBlacklistService.isRevoked(token)) {
                log.info("txId={} [JwtAuthenticationFilter] Token is revoked, deny", txId);
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }

            if (SecurityContextHolder.getContext().getAuthentication() != null) {
                log.info("txId={} [JwtAuthenticationFilter] SecurityContext already authenticated, passing through", txId);
                filterChain.doFilter(request, response);
                return;
            }

            String username = jwtService.extractUsername(token);
            log.info("txId={} [JwtAuthenticationFilter] Token subject username={}", txId, username);

            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            if (!jwtService.isTokenValid(token, userDetails)) {
                log.info("txId={} [JwtAuthenticationFilter] Invalid/expired token for username={}", txId, username);
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authentication);

            log.info("txId={} [JwtAuthenticationFilter] Authenticated username={}", txId, username);
            filterChain.doFilter(request, response);

        } catch (Exception ex) {
            log.warn("txId={} [JwtAuthenticationFilter] Unauthorized request: {} {} ({})",
                    TransactionContext.getTransactionId(),
                    request.getMethod(),
                    request.getRequestURI(),
                    ex.getClass().getSimpleName());
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        }
    }
}
