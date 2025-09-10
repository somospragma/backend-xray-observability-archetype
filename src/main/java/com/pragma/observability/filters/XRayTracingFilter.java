package com.pragma.observability.filters;

import com.amazonaws.xray.AWSXRay;
import com.amazonaws.xray.entities.Subsegment;
import com.pragma.observability.utils.CorrelationUtils;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.MDC;

import java.io.IOException;

public class XRayTracingFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;

        String transactionId = CorrelationUtils.getOrCreateTransactionId(httpRequest);
        String sessionId = CorrelationUtils.getOrCreateSessionId(httpRequest);

        MDC.put("transaction_id", transactionId);
        MDC.put("session_id", sessionId);

        Subsegment subsegment = AWSXRay.beginSubsegment("HTTP Request");
        subsegment.putAnnotation("transaction_id", transactionId);
        subsegment.putAnnotation("session_id", sessionId);
        subsegment.putMetadata("method", httpRequest.getMethod());
        subsegment.putMetadata("path", httpRequest.getRequestURI());

        try {
            chain.doFilter(request, response);
        } catch (Exception e) {
            subsegment.addException(e);
            throw e;
        } finally {
            AWSXRay.endSubsegment();
            MDC.clear();
        }
    }
}
