package com.pragma.observability.config;

import java.net.URL;

import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

import com.amazonaws.xray.AWSXRay;
import com.amazonaws.xray.AWSXRayRecorder;
import com.amazonaws.xray.AWSXRayRecorderBuilder;
import com.amazonaws.xray.slf4j.SLF4JSegmentListener;
import com.amazonaws.xray.strategy.sampling.LocalizedSamplingStrategy;
import com.pragma.observability.filters.HttpObservabilityFilter;
import com.pragma.observability.filters.XRayTracingFilter;

@Configuration
@ConditionalOnClass(AWSXRay.class)
@ConditionalOnProperty(name = "aws.xray.enabled", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(XRayProperties.class)
public class XRayAutoConfiguration {

    private final XRayProperties properties;

    public XRayAutoConfiguration(XRayProperties properties) {
        this.properties = properties;
    }

    @Bean
    @ConditionalOnMissingBean
    public AWSXRayRecorder xrayRecorder() {
        try {
            AWSXRayRecorderBuilder builder = AWSXRayRecorderBuilder.standard()
                    .withSegmentListener(new SLF4JSegmentListener());
            
            if (properties.getSamplingRulesPath() != null) {
                URL ruleFile = this.getClass().getResource(properties.getSamplingRulesPath());
                if (ruleFile != null) {
                    builder.withSamplingStrategy(new LocalizedSamplingStrategy(ruleFile));
                }
            }
            
            AWSXRayRecorder recorder = builder.build();
            AWSXRay.setGlobalRecorder(recorder);
            return recorder;
        } catch (Exception e) {
            throw new RuntimeException("Error inicializando X-Ray", e);
        }
    }

    @Bean
    @ConditionalOnProperty(name = "aws.xray.tracing-filter.enabled", havingValue = "true", matchIfMissing = true)
    public FilterRegistrationBean<XRayTracingFilter> xrayTracingFilter() {
        FilterRegistrationBean<XRayTracingFilter> registration = new FilterRegistrationBean<>(new XRayTracingFilter());
        registration.addUrlPatterns(properties.getTracingFilter().getUrlPatterns().toArray(new String[0]));
        registration.setOrder(properties.getTracingFilter().getOrder());
        return registration;
    }

    @Bean
    @ConditionalOnProperty(name = "aws.xray.observability-filter.enabled", havingValue = "true", matchIfMissing = true)
    public FilterRegistrationBean<HttpObservabilityFilter> observabilityFilter() {
        FilterRegistrationBean<HttpObservabilityFilter> registration = new FilterRegistrationBean<>(new HttpObservabilityFilter());
        registration.addUrlPatterns(properties.getObservabilityFilter().getUrlPatterns().toArray(new String[0]));
        registration.setOrder(properties.getObservabilityFilter().getOrder());
        return registration;
    }
}
