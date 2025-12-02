package com.example.gymyou.logging;

import lombok.NoArgsConstructor;

import java.util.UUID;

@NoArgsConstructor
public class TransactionContext {
    private static final ThreadLocal<String> TX_ID_HOLDER = new ThreadLocal<>();

    public static void setTransactionId(String txId) {
        TX_ID_HOLDER.set(txId);
    }

    public static String getTransactionId() {
        return TX_ID_HOLDER.get();
    }

    public static String getOrCreateTransactionId() {
        String current = TX_ID_HOLDER.get();
        if (current == null || current.isBlank()) {
            current = UUID.randomUUID().toString();
            TX_ID_HOLDER.set(current);
        }
        return current;
    }

    public static void clear() {
        TX_ID_HOLDER.remove();
    }
}

