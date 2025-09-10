package com.pragma.observability.utils;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.UUID;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

class CorrelationUtilsTest {

    @Test
    void getOrCreateTransactionId_shouldReturnExistingId_whenHeaderPresent() {
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        String expectedId = "existing-tx-id";
        when(request.getHeader("transaction_id")).thenReturn(expectedId);

        String result = CorrelationUtils.getOrCreateTransactionId(request);

        assertThat(result).isEqualTo(expectedId);
    }

    @Test
    void getOrCreateTransactionId_shouldGenerateNewId_whenHeaderMissing() {
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        when(request.getHeader("transaction_id")).thenReturn(null);

        String result = CorrelationUtils.getOrCreateTransactionId(request);

        assertThat(result).isNotNull();
        assertThat(UUID.fromString(result)).isNotNull();
    }

    @Test
    void getOrCreateSessionId_shouldReturnExistingId_whenHeaderPresent() {
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        String expectedId = "existing-session-id";
        when(request.getHeader("session_id")).thenReturn(expectedId);

        String result = CorrelationUtils.getOrCreateSessionId(request);

        assertThat(result).isEqualTo(expectedId);
    }

    @Test
    void getOrCreateSessionId_shouldGenerateNewId_whenHeaderEmpty() {
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        when(request.getHeader("session_id")).thenReturn("");

        String result = CorrelationUtils.getOrCreateSessionId(request);

        assertThat(result).isNotNull();
        assertThat(UUID.fromString(result)).isNotNull();
    }

    @Test
    void getOrGenerate_withSupplier_shouldReturnSuppliedValue_whenNotBlank() {
        String expectedValue = "supplied-value";
        Supplier<String> supplier = () -> expectedValue;

        String result = CorrelationUtils.getOrGenerate("test-header", supplier);

        assertThat(result).isEqualTo(expectedValue);
    }

    @Test
    void getOrGenerate_withSupplier_shouldGenerateUUID_whenSuppliedValueIsNull() {
        Supplier<String> supplier = () -> null;

        String result = CorrelationUtils.getOrGenerate("test-header", supplier);

        assertThat(result).isNotNull();
        assertThat(UUID.fromString(result)).isNotNull();
    }

    @Test
    void getOrGenerate_withRequest_shouldReturnHeaderValue_whenPresent() {
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        String expectedValue = "header-value";
        when(request.getHeader("custom-header")).thenReturn(expectedValue);

        String result = CorrelationUtils.getOrGenerate("custom-header", request);

        assertThat(result).isEqualTo(expectedValue);
    }

    @Test
    void getOrGenerate_withRequest_shouldGenerateUUID_whenHeaderBlank() {
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        when(request.getHeader("custom-header")).thenReturn("   ");

        String result = CorrelationUtils.getOrGenerate("custom-header", request);

        assertThat(result).isNotNull();
        assertThat(UUID.fromString(result)).isNotNull();
    }
}