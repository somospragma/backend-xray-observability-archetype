package com.pragma.observability.filters;

import com.amazonaws.xray.AWSXRay;
import com.amazonaws.xray.entities.Subsegment;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;
import org.slf4j.MDC;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class XRayTracingFilterTest {

    @Mock
    private HttpServletRequest request;
    
    @Mock
    private HttpServletResponse response;
    
    @Mock
    private FilterChain filterChain;
    
    @Mock
    private Subsegment subsegment;

    private XRayTracingFilter filter;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        filter = new XRayTracingFilter();
        MDC.clear();
    }

    @Test
    void doFilter_shouldCreateSubsegment_withRequestMetadata() throws IOException, ServletException {
        when(request.getHeader("transaction_id")).thenReturn("test-tx-id");
        when(request.getHeader("session_id")).thenReturn("test-session-id");
        when(request.getMethod()).thenReturn("GET");
        when(request.getRequestURI()).thenReturn("/api/test");

        try (MockedStatic<AWSXRay> xrayMock = mockStatic(AWSXRay.class)) {
            xrayMock.when(() -> AWSXRay.beginSubsegment("HTTP Request")).thenReturn(subsegment);

            filter.doFilter(request, response, filterChain);

            verify(subsegment).putAnnotation("transaction_id", "test-tx-id");
            verify(subsegment).putAnnotation("session_id", "test-session-id");
            verify(subsegment).putMetadata("method", "GET");
            verify(subsegment).putMetadata("path", "/api/test");
            verify(filterChain).doFilter(request, response);
            xrayMock.verify(AWSXRay::endSubsegment);
        }
    }

    @Test
    void doFilter_shouldGenerateCorrelationIds_whenHeadersMissing() throws IOException, ServletException {
        when(request.getHeader("transaction_id")).thenReturn(null);
        when(request.getHeader("session_id")).thenReturn(null);
        when(request.getMethod()).thenReturn("POST");
        when(request.getRequestURI()).thenReturn("/api/create");

        try (MockedStatic<AWSXRay> xrayMock = mockStatic(AWSXRay.class)) {
            xrayMock.when(() -> AWSXRay.beginSubsegment("HTTP Request")).thenReturn(subsegment);

            filter.doFilter(request, response, filterChain);

            verify(subsegment).putAnnotation(eq("transaction_id"), any(String.class));
            verify(subsegment).putAnnotation(eq("session_id"), any(String.class));
            verify(subsegment).putMetadata("method", "POST");
            verify(subsegment).putMetadata("path", "/api/create");
        }
    }

    @Test
    void doFilter_shouldSetMDCContext() throws IOException, ServletException {
        when(request.getHeader("transaction_id")).thenReturn("mdc-tx-id");
        when(request.getHeader("session_id")).thenReturn("mdc-session-id");

        try (MockedStatic<AWSXRay> xrayMock = mockStatic(AWSXRay.class)) {
            xrayMock.when(() -> AWSXRay.beginSubsegment("HTTP Request")).thenReturn(subsegment);

            doAnswer(invocation -> {
                assertThat(MDC.get("transaction_id")).isEqualTo("mdc-tx-id");
                assertThat(MDC.get("session_id")).isEqualTo("mdc-session-id");
                return null;
            }).when(filterChain).doFilter(request, response);

            filter.doFilter(request, response, filterChain);
        }
    }

    @Test
    void doFilter_shouldAddExceptionToSubsegment_whenChainThrowsException() throws IOException, ServletException {
        RuntimeException testException = new RuntimeException("Test exception");
        when(request.getHeader("transaction_id")).thenReturn("error-tx-id");
        when(request.getHeader("session_id")).thenReturn("error-session-id");
        doThrow(testException).when(filterChain).doFilter(any(), any());

        try (MockedStatic<AWSXRay> xrayMock = mockStatic(AWSXRay.class)) {
            xrayMock.when(() -> AWSXRay.beginSubsegment("HTTP Request")).thenReturn(subsegment);

            assertThatThrownBy(() -> filter.doFilter(request, response, filterChain))
                    .isEqualTo(testException);

            verify(subsegment).addException(testException);
            xrayMock.verify(AWSXRay::endSubsegment);
        }
    }

    @Test
    void doFilter_shouldClearMDC_afterProcessing() throws IOException, ServletException {
        when(request.getHeader("transaction_id")).thenReturn("cleanup-tx-id");

        try (MockedStatic<AWSXRay> xrayMock = mockStatic(AWSXRay.class)) {
            xrayMock.when(() -> AWSXRay.beginSubsegment("HTTP Request")).thenReturn(subsegment);

            filter.doFilter(request, response, filterChain);

            assertThat(MDC.getCopyOfContextMap()).isNullOrEmpty();
        }
    }

    @Test
    void doFilter_shouldClearMDC_evenWhenExceptionThrown() throws IOException, ServletException {
        when(request.getHeader("transaction_id")).thenReturn("exception-tx-id");
        doThrow(new ServletException("Test")).when(filterChain).doFilter(any(), any());

        try (MockedStatic<AWSXRay> xrayMock = mockStatic(AWSXRay.class)) {
            xrayMock.when(() -> AWSXRay.beginSubsegment("HTTP Request")).thenReturn(subsegment);

            try {
                filter.doFilter(request, response, filterChain);
            } catch (ServletException e) {
                // Expected
            }

            assertThat(MDC.getCopyOfContextMap()).isNullOrEmpty();
        }
    }
}