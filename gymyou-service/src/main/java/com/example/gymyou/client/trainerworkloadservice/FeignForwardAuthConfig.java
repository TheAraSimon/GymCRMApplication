package com.example.gymyou.client.trainerworkloadservice;

import com.example.gymyou.logging.TransactionContext;
import feign.RequestInterceptor;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Configuration
@EnableConfigurationProperties(WorkloadApiKeyProperties.class)
public class FeignForwardAuthConfig {

    @Bean
    public RequestInterceptor feignRequestContextPropagationInterceptor(WorkloadApiKeyProperties properties) {
        return template -> {
            template.header(
                    properties.header() == null || properties.header().isBlank() ? "X-API-KEY" : properties.header(),
                    properties.value()
            );

            String txId = TransactionContext.getTransactionId();
            if (txId == null || txId.isBlank()) {
                HttpServletRequest req = currentRequest();
                if (req != null) {
                    txId = req.getHeader(TransactionContext.TX_HEADER);
                }
            }
            if (txId == null || txId.isBlank()) {
                txId = TransactionContext.getOrCreateTransactionId();
            } else {
                TransactionContext.setTransactionId(txId);
            }

            template.header(TransactionContext.TX_HEADER, txId);
        };
    }

    private static HttpServletRequest currentRequest() {
        RequestAttributes attrs = RequestContextHolder.getRequestAttributes();
        return (attrs instanceof ServletRequestAttributes sra) ? sra.getRequest() : null;
    }
}
