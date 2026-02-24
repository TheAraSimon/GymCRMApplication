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

    /** Снимок всего MDC (нужно для переносов между потоками). */
    public static Map<String, String> snapshotMdc() {
        return MDC.getCopyOfContextMap();
    }

    /** Выполнить код в текущем потоке, временно установив MDC (и откатив назад). */
    public static <T> T withMdc(Map<String, String> mdc, Supplier<T> supplier) {
        Map<String, String> prev = MDC.getCopyOfContextMap();
        try {
            if (mdc == null) {
                MDC.clear();
            } else {
                MDC.setContextMap(mdc);
            }
            return supplier.get();
        } finally {
            if (prev == null) MDC.clear();
            else MDC.setContextMap(prev);
        }
    }

    /** Упрощённый вариант: выполнить с конкретным txId. */
    public static <T> T withTransactionId(String txId, Supplier<T> supplier) {
        Map<String, String> prev = MDC.getCopyOfContextMap();
        try {
            if (txId != null && !txId.isBlank()) MDC.put(TX_ID, txId);
            return supplier.get();
        } finally {
            if (prev == null) MDC.clear();
            else MDC.setContextMap(prev);
        }
    }
}
