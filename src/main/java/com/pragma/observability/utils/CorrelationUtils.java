package com.pragma.observability.utils;

import jakarta.servlet.http.HttpServletRequest;

import java.util.UUID;
import java.util.function.Supplier;

public class CorrelationUtils {

    public static final String TRANSACTION_ID = "transaction_id";
    public static final String SESSION_ID = "session_id";

    public static String getOrCreateTransactionId(HttpServletRequest request) {
        String txId = request.getHeader("transaction_id");
        return (txId != null && !txId.isEmpty()) ? txId : UUID.randomUUID().toString();
    }

    public static String getOrCreateSessionId(HttpServletRequest request) {
        String sessionId = request.getHeader("session_id");
        return (sessionId != null && !sessionId.isEmpty()) ? sessionId : UUID.randomUUID().toString();
    }

    public static String getOrGenerate(String headerName, Supplier<String> supplier) {
        String value = supplier.get();
        return (value != null && !value.isBlank()) ? value : UUID.randomUUID().toString();
    }

    public static String getOrGenerate(String headerName, HttpServletRequest request) {
        String value = request.getHeader(headerName);
        return (value != null && !value.isBlank()) ? value : UUID.randomUUID().toString();
    }
}