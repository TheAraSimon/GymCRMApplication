package org.example.trainerworkloadservice.logging;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;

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

        String txId = (incoming != null && !incoming.isBlank())
                ? incoming
                : UUID.randomUUID().toString();
        TransactionContext.setTransactionId(txId);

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

