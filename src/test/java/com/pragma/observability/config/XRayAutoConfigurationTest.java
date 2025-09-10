package com.pragma.observability.config;

import com.amazonaws.xray.AWSXRay;
import com.pragma.observability.filters.HttpObservabilityFilter;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.web.servlet.FilterRegistrationBean;

import static org.assertj.core.api.Assertions.assertThat;

class XRayAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(XRayAutoConfiguration.class);

    @Test
    void shouldCreateHttpObservabilityFilter() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(HttpObservabilityFilter.class);
        });
    }

    @Test
    void shouldCreateFilterRegistrationBean() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(FilterRegistrationBean.class);
            
            FilterRegistrationBean<?> registration = context.getBean(FilterRegistrationBean.class);
            assertThat(registration.getOrder()).isEqualTo(1);
            assertThat(registration.getUrlPatterns()).contains("/*");
        });
    }

    @Test
    void shouldInitializeXRay() {
        contextRunner.run(context -> {
            assertThat(AWSXRay.getGlobalRecorder()).isNotNull();
        });
    }

    @Test
    void shouldNotLoadConfiguration_whenXRayClassNotPresent() {
        new ApplicationContextRunner()
                .withClassLoader(new FilteredClassLoader(AWSXRay.class))
                .withUserConfiguration(XRayAutoConfiguration.class)
                .run(context -> {
                    assertThat(context).doesNotHaveBean(XRayAutoConfiguration.class);
                });
    }

    private static class FilteredClassLoader extends ClassLoader {
        private final Class<?> filteredClass;

        FilteredClassLoader(Class<?> filteredClass) {
            super(XRayAutoConfigurationTest.class.getClassLoader());
            this.filteredClass = filteredClass;
        }

        @Override
        protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
            if (filteredClass.getName().equals(name)) {
                throw new ClassNotFoundException();
            }
            return super.loadClass(name, resolve);
        }
    }
}