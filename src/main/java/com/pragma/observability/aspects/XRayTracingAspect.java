package com.pragma.observability.aspects;

import com.amazonaws.xray.AWSXRay;
import com.amazonaws.xray.entities.Subsegment;
import com.pragma.observability.annotations.XRayTraced;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class XRayTracingAspect {

    @Around("@annotation(xrayTraced)")
    public Object traceMethod(ProceedingJoinPoint joinPoint, XRayTraced xrayTraced) throws Throwable {
        System.out.println("XRayTracingAspect.traceMethod()");
        String subsegmentName = xrayTraced.value().isEmpty()
            ? joinPoint.getSignature().getName() 
            : xrayTraced.value();
            
        Subsegment subsegment = AWSXRay.beginSubsegment(subsegmentName);
        
        try {
            subsegment.putAnnotation("class", joinPoint.getTarget().getClass().getSimpleName());
            subsegment.putAnnotation("method", joinPoint.getSignature().getName());
            
            Object result = joinPoint.proceed();
            subsegment.putAnnotation("success", true);
            return result;
        } catch (Exception e) {
            subsegment.addException(e);
            subsegment.putAnnotation("success", false);
            throw e;
        } finally {
            AWSXRay.endSubsegment();
        }
    }
}