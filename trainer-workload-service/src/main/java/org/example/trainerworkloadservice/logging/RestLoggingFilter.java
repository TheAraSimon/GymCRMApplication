package org.example.trainerworkloadservice.logging;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Slf4j
@Component
public class RestLoggingFilter implements Filter {

    @Override
    public void doFilter(
            ServletRequest request,
            ServletResponse response,
            FilterChain chain
    ) throws IOException, ServletException {

        HttpServletRequest httpReq = (HttpServletRequest) request;

        String txId = TransactionContext.getTransactionId();

        log.info("txId={} REST call: method={}, uri={}, query={}",
                txId,
                httpReq.getMethod(),
                httpReq.getRequestURI(),
                httpReq.getQueryString());

        chain.doFilter(request, response);
    }
}

