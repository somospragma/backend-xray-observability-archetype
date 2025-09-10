package com.pragma.observability.config;

import com.amazonaws.xray.AWSXRayRecorder;
import com.pragma.observability.filters.HttpObservabilityFilter;
import com.pragma.observability.filters.XRayTracingFilter;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.web.servlet.FilterRegistrationBean;

import static org.assertj.core.api.Assertions.assertThat;

class XRayAutoConfigurationIntegrationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(XRayAutoConfiguration.class);

    @Test
    void shouldCreateXRayRecorder() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(AWSXRayRecorder.class);
        });
    }

    @Test
    void shouldCreateTracingFilter_whenEnabled() {
        contextRunner
                .withPropertyValues("aws.xray.tracing-filter.enabled=true")
                .run(context -> {
                    assertThat(context).hasBean("xrayTracingFilter");
                    FilterRegistrationBean<?> registration = (FilterRegistrationBean<?>) context.getBean("xrayTracingFilter");
                    assertThat(registration.getFilter()).isInstanceOf(XRayTracingFilter.class);
                });
    }

    @Test
    void shouldCreateObservabilityFilter_whenEnabled() {
        contextRunner
                .withPropertyValues("aws.xray.observability-filter.enabled=true")
                .run(context -> {
                    assertThat(context).hasBean("observabilityFilter");
                    FilterRegistrationBean<?> registration = (FilterRegistrationBean<?>) context.getBean("observabilityFilter");
                    assertThat(registration.getFilter()).isInstanceOf(HttpObservabilityFilter.class);
                });
    }

    @Test
    void shouldNotCreateFilters_whenDisabled() {
        contextRunner
                .withPropertyValues(
                        "aws.xray.tracing-filter.enabled=false",
                        "aws.xray.observability-filter.enabled=false"
                )
                .run(context -> {
                    assertThat(context).doesNotHaveBean("xrayTracingFilter");
                    assertThat(context).doesNotHaveBean("observabilityFilter");
                });
    }

    @Test
    void shouldNotLoadConfiguration_whenXRayDisabled() {
        new ApplicationContextRunner()
                .withUserConfiguration(XRayAutoConfiguration.class)
                .withPropertyValues("aws.xray.enabled=false")
                .run(context -> {
                    assertThat(context).doesNotHaveBean(XRayAutoConfiguration.class);
                });
    }

    @Test
    void shouldConfigureCustomUrlPatterns() {
        contextRunner
                .withPropertyValues(
                        "aws.xray.tracing-filter.url-patterns[0]=/api/*",
                        "aws.xray.tracing-filter.url-patterns[1]=/health",
                        "aws.xray.tracing-filter.order=5"
                )
                .run(context -> {
                    FilterRegistrationBean<?> registration = (FilterRegistrationBean<?>) context.getBean("xrayTracingFilter");
                    assertThat(registration.getUrlPatterns()).containsExactly("/api/*", "/health");
                    assertThat(registration.getOrder()).isEqualTo(5);
                });
    }
}