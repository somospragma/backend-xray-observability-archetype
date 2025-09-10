package com.pragma.observability.aspects;

import com.amazonaws.xray.AWSXRay;
import com.amazonaws.xray.entities.Subsegment;
import com.pragma.observability.annotations.XRayTraced;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class XRayTracingAspectTest {

    @Mock
    private ProceedingJoinPoint joinPoint;
    
    @Mock
    private Signature signature;
    
    @Mock
    private XRayTraced xrayTraced;
    
    @Mock
    private Subsegment subsegment;

    private XRayTracingAspect aspect;
    private Object target;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        aspect = new XRayTracingAspect();
        target = new TestService();
        
        when(joinPoint.getTarget()).thenReturn(target);
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.getName()).thenReturn("testMethod");
    }

    @Test
    void traceMethod_shouldUseCustomName_whenAnnotationHasValue() throws Throwable {
        when(xrayTraced.value()).thenReturn("custom-operation");
        String expectedResult = "test-result";
        when(joinPoint.proceed()).thenReturn(expectedResult);

        try (MockedStatic<AWSXRay> xrayMock = mockStatic(AWSXRay.class)) {
            xrayMock.when(() -> AWSXRay.beginSubsegment("custom-operation")).thenReturn(subsegment);

            Object result = aspect.traceMethod(joinPoint, xrayTraced);

            assertThat(result).isEqualTo(expectedResult);
            verify(subsegment).putAnnotation("class", "TestService");
            verify(subsegment).putAnnotation("method", "testMethod");
            verify(subsegment).putAnnotation("success", true);
            xrayMock.verify(AWSXRay::endSubsegment);
        }
    }

    @Test
    void traceMethod_shouldUseMethodName_whenAnnotationValueEmpty() throws Throwable {
        when(xrayTraced.value()).thenReturn("");
        when(joinPoint.proceed()).thenReturn("result");

        try (MockedStatic<AWSXRay> xrayMock = mockStatic(AWSXRay.class)) {
            xrayMock.when(() -> AWSXRay.beginSubsegment("testMethod")).thenReturn(subsegment);

            aspect.traceMethod(joinPoint, xrayTraced);

            verify(subsegment).putAnnotation("success", true);
        }
    }

    @Test
    void traceMethod_shouldHandleException_andRethrow() throws Throwable {
        RuntimeException testException = new RuntimeException("Test exception");
        when(xrayTraced.value()).thenReturn("error-operation");
        when(joinPoint.proceed()).thenThrow(testException);

        try (MockedStatic<AWSXRay> xrayMock = mockStatic(AWSXRay.class)) {
            xrayMock.when(() -> AWSXRay.beginSubsegment("error-operation")).thenReturn(subsegment);

            assertThatThrownBy(() -> aspect.traceMethod(joinPoint, xrayTraced))
                    .isEqualTo(testException);

            verify(subsegment).addException(testException);
            verify(subsegment).putAnnotation("success", false);
            xrayMock.verify(AWSXRay::endSubsegment);
        }
    }

    @Test
    void traceMethod_shouldAlwaysEndSubsegment_evenOnException() throws Throwable {
        when(xrayTraced.value()).thenReturn("cleanup-test");
        when(joinPoint.proceed()).thenThrow(new RuntimeException("Test"));

        try (MockedStatic<AWSXRay> xrayMock = mockStatic(AWSXRay.class)) {
            xrayMock.when(() -> AWSXRay.beginSubsegment("cleanup-test")).thenReturn(subsegment);

            try {
                aspect.traceMethod(joinPoint, xrayTraced);
            } catch (RuntimeException e) {
                // Expected
            }

            xrayMock.verify(AWSXRay::endSubsegment);
        }
    }

    private static class TestService {
        // Test class for mocking
    }
}