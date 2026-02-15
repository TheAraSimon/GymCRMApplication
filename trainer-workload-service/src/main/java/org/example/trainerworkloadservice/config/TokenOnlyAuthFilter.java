package org.example.trainerworkloadservice.config;

import feign.FeignException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.trainerworkloadservice.logging.TransactionContext;
import org.example.trainerworkloadservice.service.TokenIntrospectionService;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class TokenOnlyAuthFilter extends OncePerRequestFilter {

    private final TokenIntrospectionService tokenIntrospectionService;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();

        return path.startsWith("/h2-console")
                || path.startsWith("/actuator")
                || path.startsWith("/v3/api-docs")
                || path.startsWith("/swagger-ui")
                || path.equals("/swagger-ui.html")
                || path.startsWith("/webjars");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) {

        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        String txId = request.getHeader(TransactionContext.TX_HEADER);

        if (authHeader == null || authHeader.isBlank() || !authHeader.startsWith("Bearer ")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        try {
            log.info("txId={} [AuthFilter] Calling introspection...", txId);
            tokenIntrospectionService.validate();
            log.info("txId={} [AuthFilter] Introspection OK -> proceed", txId);
            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                    "introspected-token",
                    null,
                    List.of()
            );
            SecurityContextHolder.getContext().setAuthentication(authentication);
            filterChain.doFilter(request, response);

        } catch (FeignException e) {
            log.warn("FeignException: {}", e.getMessage(), e);
            int status = e.status();
            response.setStatus(status == 401
                    ? HttpServletResponse.SC_UNAUTHORIZED
                    : HttpServletResponse.SC_SERVICE_UNAVAILABLE);

        } catch (Exception e) {
            log.warn("Unexpected auth error: {}", e.getMessage(), e);
            response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);

        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
