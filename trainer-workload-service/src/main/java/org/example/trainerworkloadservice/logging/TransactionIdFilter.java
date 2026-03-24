package org.example.trainerworkloadservice.logging;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Slf4j
@Component
public class TransactionIdFilter implements Filter {

    @Override
    public void doFilter(
            ServletRequest request,
            ServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        HttpServletRequest httpReq = (HttpServletRequest) request;
        HttpServletResponse httpRes = (HttpServletResponse) response;

        String incoming = httpReq.getHeader(TransactionContext.TX_HEADER);

        if (incoming != null && !incoming.isBlank()) {
            TransactionContext.setTransactionId(incoming);
        } else {
            TransactionContext.getOrCreateTransactionId();
        }

        String txId = TransactionContext.getTransactionId();

        httpRes.setHeader(TransactionContext.TX_HEADER, txId);

        try {
            log.info("TRANSACTION START service={} method={} uri={} query={} txId={}",
                    httpReq.getServerName(),
                    httpReq.getMethod(),
                    httpReq.getRequestURI(),
                    httpReq.getQueryString(),
                    txId);
            filterChain.doFilter(request, response);
        } finally {

            log.info("TRANSACTION END status={} service={} method={} uri={} query={} txId={}",
                    httpRes.getStatus(),
                    httpReq.getServerName(),
                    httpReq.getMethod(),
                    httpReq.getRequestURI(),
                    httpReq.getQueryString(),
                    txId);
            TransactionContext.clear();
        }
    }

}

