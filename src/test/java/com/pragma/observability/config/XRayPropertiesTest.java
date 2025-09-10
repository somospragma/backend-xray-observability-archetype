package com.pragma.observability.config;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class XRayPropertiesTest {

    @Test
    void shouldHaveDefaultValues() {
        XRayProperties properties = new XRayProperties();
        
        assertThat(properties.isEnabled()).isTrue();
        assertThat(properties.getSamplingRulesPath()).isEqualTo("/sampling-rules.json");
        assertThat(properties.getTracingFilter().isEnabled()).isTrue();
        assertThat(properties.getObservabilityFilter().isEnabled()).isTrue();
    }

    @Test
    void shouldAllowCustomConfiguration() {
        XRayProperties properties = new XRayProperties();
        properties.setEnabled(false);
        properties.setSamplingRulesPath("/custom-rules.json");
        
        XRayProperties.FilterProperties tracingFilter = new XRayProperties.FilterProperties();
        tracingFilter.setEnabled(false);
        tracingFilter.setUrlPatterns(List.of("/api/*", "/health"));
        tracingFilter.setOrder(10);
        properties.setTracingFilter(tracingFilter);
        
        assertThat(properties.isEnabled()).isFalse();
        assertThat(properties.getSamplingRulesPath()).isEqualTo("/custom-rules.json");
        assertThat(properties.getTracingFilter().isEnabled()).isFalse();
        assertThat(properties.getTracingFilter().getUrlPatterns()).containsExactly("/api/*", "/health");
        assertThat(properties.getTracingFilter().getOrder()).isEqualTo(10);
    }

    @Test
    void filterProperties_shouldHaveDefaultValues() {
        XRayProperties.FilterProperties filter = new XRayProperties.FilterProperties();
        
        assertThat(filter.isEnabled()).isTrue();
        assertThat(filter.getUrlPatterns()).containsExactly("/*");
        assertThat(filter.getOrder()).isEqualTo(1);
    }
}