package com.pragma.observability.service;

import com.amazonaws.xray.AWSXRay;
import com.amazonaws.xray.entities.Subsegment;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.function.Supplier;

@Service
public class XRayService {

    public <T> T trace(String name, Supplier<T> operation) {
        return trace(name, operation, null);
    }

    public <T> T trace(String name, Supplier<T> operation, Map<String, Object> metadata) {
        Subsegment subsegment = AWSXRay.beginSubsegment(name);
        
        try {
            if (metadata != null) {
                metadata.forEach(subsegment::putMetadata);
            }
            
            T result = operation.get();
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

    public void traceVoid(String name, Runnable operation) {
        traceVoid(name, operation, null);
    }

    public void traceVoid(String name, Runnable operation, Map<String, Object> metadata) {
        trace(name, () -> {
            operation.run();
            return null;
        }, metadata);
    }

    public void addAnnotation(String key, Object value) {
        try {
            Subsegment subsegment = AWSXRay.getCurrentSubsegment();
            if (value instanceof String) {
                subsegment.putAnnotation(key, (String) value);
            } else if (value instanceof Number) {
                subsegment.putAnnotation(key, (Number) value);
            } else if (value instanceof Boolean) {
                subsegment.putAnnotation(key, (Boolean) value);
            } else {
                subsegment.putAnnotation(key, String.valueOf(value));
            }
        } catch (Exception e) {
            // Silently ignore if no active subsegment
        }
    }

    public void addMetadata(String key, Object value) {
        try {
            AWSXRay.getCurrentSubsegment().putMetadata(key, value);
        } catch (Exception e) {
            // Silently ignore if no active subsegment
        }
    }
}