package com.example.gymyou.logging;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.atomic.LongAdder;

@Slf4j
@Component
public class TransactionIdFilter implements Filter {

    private final LongAdder requests = new LongAdder();
    public void increment() { requests.increment(); }
    public long drain() { long v = requests.sum(); requests.reset(); return v; }

    @Override
    public void doFilter(
            ServletRequest request,
            ServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        increment();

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
