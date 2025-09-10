package com.pragma.observability.filters;

import com.pragma.observability.utils.CorrelationUtils;
import com.amazonaws.xray.AWSXRay;
import com.amazonaws.xray.entities.Subsegment;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.MDC;

import java.io.IOException;

public class HttpObservabilityFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        if (!(request instanceof HttpServletRequest httpRequest)) {
            chain.doFilter(request, response);
            return;
        }

        // Obtener o generar correlación
        String transactionId = CorrelationUtils.getOrGenerate(CorrelationUtils.TRANSACTION_ID, httpRequest);
        String sessionId     = CorrelationUtils.getOrGenerate(CorrelationUtils.SESSION_ID, httpRequest);

        // Poner en MDC para logs
        MDC.put(CorrelationUtils.TRANSACTION_ID, transactionId);
        MDC.put(CorrelationUtils.SESSION_ID, sessionId);

        // Poner en X-Ray subsegment
        Subsegment subsegment = AWSXRay.beginSubsegment("HttpObservabilityFilter");
        subsegment.putAnnotation("transaction_id", transactionId);
        subsegment.putAnnotation("session_id", sessionId);

        try {
            chain.doFilter(request, response);
        } finally {
            // Limpiar contexto
            AWSXRay.endSubsegment();
            MDC.remove(CorrelationUtils.TRANSACTION_ID);
            MDC.remove(CorrelationUtils.SESSION_ID);
        }
    }
}
