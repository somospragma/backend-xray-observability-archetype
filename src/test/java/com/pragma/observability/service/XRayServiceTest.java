package com.pragma.observability.service;

import com.amazonaws.xray.AWSXRay;
import com.amazonaws.xray.entities.Subsegment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;

import java.util.Map;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class XRayServiceTest {

    @Mock
    private Subsegment subsegment;

    private XRayService xrayService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        xrayService = new XRayService();
    }

    @Test
    void trace_shouldExecuteOperation_andReturnResult() {
        String expectedResult = "test-result";
        Supplier<String> operation = () -> expectedResult;

        try (MockedStatic<AWSXRay> xrayMock = mockStatic(AWSXRay.class)) {
            xrayMock.when(() -> AWSXRay.beginSubsegment("test-operation")).thenReturn(subsegment);

            String result = xrayService.trace("test-operation", operation);

            assertThat(result).isEqualTo(expectedResult);
            verify(subsegment).putAnnotation("success", true);
            xrayMock.verify(AWSXRay::endSubsegment);
        }
    }

    @Test
    void trace_shouldAddMetadata_whenProvided() {
        Map<String, Object> metadata = Map.of("key1", "value1", "key2", 123);
        Supplier<String> operation = () -> "result";

        try (MockedStatic<AWSXRay> xrayMock = mockStatic(AWSXRay.class)) {
            xrayMock.when(() -> AWSXRay.beginSubsegment("test-operation")).thenReturn(subsegment);

            xrayService.trace("test-operation", operation, metadata);

            verify(subsegment).putMetadata("key1", "value1");
            verify(subsegment).putMetadata("key2", 123);
        }
    }

    @Test
    void trace_shouldHandleException_andRethrow() {
        RuntimeException testException = new RuntimeException("Test exception");
        Supplier<String> operation = () -> { throw testException; };

        try (MockedStatic<AWSXRay> xrayMock = mockStatic(AWSXRay.class)) {
            xrayMock.when(() -> AWSXRay.beginSubsegment("test-operation")).thenReturn(subsegment);

            assertThatThrownBy(() -> xrayService.trace("test-operation", operation))
                    .isEqualTo(testException);

            verify(subsegment).addException(testException);
            verify(subsegment).putAnnotation("success", false);
            xrayMock.verify(AWSXRay::endSubsegment);
        }
    }

    @Test
    void traceVoid_shouldExecuteRunnable() {
        Runnable operation = mock(Runnable.class);

        try (MockedStatic<AWSXRay> xrayMock = mockStatic(AWSXRay.class)) {
            xrayMock.when(() -> AWSXRay.beginSubsegment("void-operation")).thenReturn(subsegment);

            xrayService.traceVoid("void-operation", operation);

            verify(operation).run();
            verify(subsegment).putAnnotation("success", true);
        }
    }

    @Test
    void addAnnotation_shouldAddToCurrentSubsegment() {
        try (MockedStatic<AWSXRay> xrayMock = mockStatic(AWSXRay.class)) {
            xrayMock.when(AWSXRay::getCurrentSubsegment).thenReturn(subsegment);

            xrayService.addAnnotation("test-key", "test-value");

            verify(subsegment).putAnnotation("test-key", "test-value");
        }
    }

    @Test
    void addAnnotation_shouldIgnoreException_whenNoActiveSubsegment() {
        try (MockedStatic<AWSXRay> xrayMock = mockStatic(AWSXRay.class)) {
            xrayMock.when(AWSXRay::getCurrentSubsegment).thenThrow(new RuntimeException("No active subsegment"));

            xrayService.addAnnotation("test-key", "test-value");
        }
    }

    @Test
    void addMetadata_shouldAddToCurrentSubsegment() {
        try (MockedStatic<AWSXRay> xrayMock = mockStatic(AWSXRay.class)) {
            xrayMock.when(AWSXRay::getCurrentSubsegment).thenReturn(subsegment);

            xrayService.addMetadata("test-key", "test-value");

            verify(subsegment).putMetadata("test-key", "test-value");
        }
    }
}