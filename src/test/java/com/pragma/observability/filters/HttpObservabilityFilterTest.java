package com.pragma.observability.filters;

import com.amazonaws.xray.AWSXRay;
import com.amazonaws.xray.AWSXRayRecorder;
import com.amazonaws.xray.entities.Segment;
import com.amazonaws.xray.entities.Subsegment;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class HttpObservabilityFilterTest {

    @Mock
    private HttpServletRequest request;
    
    @Mock
    private HttpServletResponse response;
    
    @Mock
    private FilterChain filterChain;
    
    @Mock
    private AWSXRayRecorder recorder;
    
    @Mock
    private Segment segment;
    
    @Mock
    private Subsegment subsegment;

    private HttpObservabilityFilter filter;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        filter = new HttpObservabilityFilter();
        MDC.clear();
    }

    @Test
    void doFilter_shouldProcessHttpRequest_andSetCorrelationIds() throws IOException, ServletException {
        when(request.getHeader("transaction_id")).thenReturn("test-tx-id");
        when(request.getHeader("session_id")).thenReturn("test-session-id");

        try (MockedStatic<AWSXRay> xrayMock = mockStatic(AWSXRay.class)) {
            xrayMock.when(() -> AWSXRay.beginSubsegment("HttpObservabilityFilter")).thenReturn(subsegment);

            filter.doFilter(request, response, filterChain);

            verify(filterChain).doFilter(request, response);
            verify(subsegment).putAnnotation("transaction_id", "test-tx-id");
            verify(subsegment).putAnnotation("session_id", "test-session-id");
            xrayMock.verify(AWSXRay::endSubsegment);
        }
    }

    @Test
    void doFilter_shouldGenerateIds_whenHeadersMissing() throws IOException, ServletException {
        when(request.getHeader("transaction_id")).thenReturn(null);
        when(request.getHeader("session_id")).thenReturn(null);

        try (MockedStatic<AWSXRay> xrayMock = mockStatic(AWSXRay.class)) {
            xrayMock.when(() -> AWSXRay.beginSubsegment("HttpObservabilityFilter")).thenReturn(subsegment);

            filter.doFilter(request, response, filterChain);

            verify(subsegment).putAnnotation(eq("transaction_id"), any(String.class));
            verify(subsegment).putAnnotation(eq("session_id"), any(String.class));
        }
    }

    @Test
    void doFilter_shouldCleanupMDC_afterProcessing() throws IOException, ServletException {
        when(request.getHeader("transaction_id")).thenReturn("test-tx-id");

        try (MockedStatic<AWSXRay> xrayMock = mockStatic(AWSXRay.class)) {
            xrayMock.when(() -> AWSXRay.beginSubsegment("HttpObservabilityFilter")).thenReturn(subsegment);

            filter.doFilter(request, response, filterChain);

            assertThat(MDC.get("transaction_id")).isNull();
            assertThat(MDC.get("session_id")).isNull();
        }
    }

    @Test
    void doFilter_shouldPassThrough_whenNotHttpRequest() throws IOException, ServletException {
        ServletRequest nonHttpRequest = mock(ServletRequest.class);

        filter.doFilter(nonHttpRequest, response, filterChain);

        verify(filterChain).doFilter(nonHttpRequest, response);
        verifyNoInteractions(subsegment);
    }

    @Test
    void doFilter_shouldCleanupResources_whenExceptionThrown() throws IOException, ServletException {
        when(request.getHeader("transaction_id")).thenReturn("test-tx-id");
        doThrow(new ServletException("Test exception")).when(filterChain).doFilter(any(), any());

        try (MockedStatic<AWSXRay> xrayMock = mockStatic(AWSXRay.class)) {
            xrayMock.when(() -> AWSXRay.beginSubsegment("HttpObservabilityFilter")).thenReturn(subsegment);

            try {
                filter.doFilter(request, response, filterChain);
            } catch (ServletException e) {
                // Expected
            }

            xrayMock.verify(AWSXRay::endSubsegment);
            assertThat(MDC.get("transaction_id")).isNull();
        }
    }
}