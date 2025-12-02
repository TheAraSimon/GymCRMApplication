package com.example.gymyou.logging;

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
    private static final String HEADER_NAME = "X-Transaction-Id";

    @Override
    public void doFilter(
            ServletRequest request,
            ServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        HttpServletRequest httpReq = (HttpServletRequest) request;
        HttpServletResponse httpRes = (HttpServletResponse) response;

        String txId = httpReq.getHeader(HEADER_NAME);
        if (txId == null || txId.isBlank()) {
            txId = UUID.randomUUID().toString();
        }

        TransactionContext.setTransactionId(txId);

        try {
            httpRes.setHeader(HEADER_NAME, txId);
            log.info("txId={} START {} {}", txId, httpReq.getMethod(), httpReq.getRequestURI());
            filterChain.doFilter(request, response);
        } finally {
            log.info("txId={} END {} {} status={}",
                    txId, httpReq.getMethod(), httpReq.getRequestURI(), httpRes.getStatus());
            TransactionContext.clear();
        }
    }
}
