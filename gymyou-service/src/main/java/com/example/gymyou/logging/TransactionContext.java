package com.example.gymyou.logging;

import org.slf4j.MDC;

import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

public class TransactionContext {
    public static final String TX_HEADER = "X-Transaction-Id";
    private static final String TX_ID = "txId";

    public static void setTransactionId(String txId) {
        MDC.put(TX_ID, txId);
    }

    public static String getTransactionId() {
        return MDC.get(TX_ID);
    }

    public static String getOrCreateTransactionId() {
        String current = MDC.get(TX_ID);
        if (current == null || current.isBlank()) {
            current = UUID.randomUUID().toString();
            MDC.put(TX_ID, current);
        }
        return current;
    }

    public static void clear() {
        MDC.remove(TX_ID);
    }
}
