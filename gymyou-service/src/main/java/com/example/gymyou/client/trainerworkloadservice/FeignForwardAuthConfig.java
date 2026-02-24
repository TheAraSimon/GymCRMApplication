package com.example.gymyou.client.trainerworkloadservice;

import com.example.gymyou.logging.TransactionContext;
import feign.RequestInterceptor;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Configuration
public class FeignForwardAuthConfig {

    @Value("${workload.api-key.header:X-API-KEY}")
    private String apiKeyHeader;

    @Value("${workload.api-key.value}")
    private String apiKeyValue;

    @Bean
    public RequestInterceptor feignRequestContextPropagationInterceptor() {
        return template -> {

            template.header(apiKeyHeader, apiKeyValue);

            String txId = TransactionContext.getTransactionId();
            if (txId == null || txId.isBlank()) {
                HttpServletRequest req = currentRequest();
                if (req != null) {
                    txId = req.getHeader(TransactionContext.TX_HEADER);
                }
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
