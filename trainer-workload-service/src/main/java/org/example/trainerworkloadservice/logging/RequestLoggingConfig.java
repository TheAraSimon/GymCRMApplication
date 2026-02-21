package org.example.trainerworkloadservice.logging;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.CommonsRequestLoggingFilter;

@Configuration
@Slf4j
public class RequestLoggingConfig {

    @Bean
    public CommonsRequestLoggingFilter commonsRequestLoggingFilter() {
        log.info("RequestLoggingConfig: CommonsRequestLoggingFilter created");
        return new CommonsRequestLoggingFilter() {

            {
                setIncludeQueryString(true);
                setIncludePayload(false);
                setIncludeHeaders(false);
                setBeforeMessagePrefix("REST call: ");
            }

            @Override
            protected void beforeRequest(HttpServletRequest request, String message) {
                log.info("txId={} {}", TransactionContext.getTransactionId(), message);
            }

            @Override
            protected void afterRequest(HttpServletRequest request, String message) {
            }
        };
    }
}
