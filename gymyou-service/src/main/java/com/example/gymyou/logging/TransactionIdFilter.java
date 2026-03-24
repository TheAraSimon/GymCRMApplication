package com.example.gymyou.logging;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.concurrent.atomic.LongAdder;

@Slf4j
@Component
public class TransactionIdFilter implements Filter {

    private final LongAdder requests = new LongAdder();

    public void increment() {
        requests.increment();
    }

    public long drain() {
        long v = requests.sum();
        requests.reset();
        return v;
    }

    @Override
    public void doFilter(
            ServletRequest request,
            ServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        increment();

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
