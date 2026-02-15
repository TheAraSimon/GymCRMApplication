package org.example.trainerworkloadservice.config;

import feign.RequestInterceptor;
import jakarta.servlet.http.HttpServletRequest;
import org.example.trainerworkloadservice.logging.TransactionContext;
import org.springframework.http.HttpHeaders;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Configuration
public class FeignForwardAuthConfig {

    @Bean
    public RequestInterceptor forwardAuthAndTxId() {
        return template -> {
            HttpServletRequest req = currentRequest();
            if (req == null) {
                return;
            }

            String auth = req.getHeader(HttpHeaders.AUTHORIZATION);
            if (auth != null && !auth.isBlank()) {
                template.header(HttpHeaders.AUTHORIZATION, auth);
            }

            String txId = TransactionContext.getTransactionId();
            if (txId == null || txId.isBlank()) {
                txId = req.getHeader(TransactionContext.TX_HEADER);
            }
            if (txId != null && !txId.isBlank()) {
                template.header(TransactionContext.TX_HEADER, txId);
            }
        };
    }

    private static HttpServletRequest currentRequest() {
        RequestAttributes attrs = RequestContextHolder.getRequestAttributes();
        return (attrs instanceof ServletRequestAttributes sra) ? sra.getRequest() : null;
    }
}
