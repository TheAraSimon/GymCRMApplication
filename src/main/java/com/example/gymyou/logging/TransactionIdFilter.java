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

    @Override
    public void doFilter(
            ServletRequest request,
            ServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        HttpServletRequest httpReq = (HttpServletRequest) request;
        HttpServletResponse httpRes = (HttpServletResponse) response;

        String txId = UUID.randomUUID().toString();

        TransactionContext.setTransactionId(UUID.randomUUID().toString());

        try {
            log.info("txId={} START {} {}", txId, httpReq.getMethod(), httpReq.getRequestURI());
            filterChain.doFilter(request, response);
        } finally {
            log.info("txId={} END {} {} status={}",
                    txId, httpReq.getMethod(), httpReq.getRequestURI(), httpRes.getStatus());
            TransactionContext.clear();
        }
    }
}
