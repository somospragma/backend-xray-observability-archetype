package com.pragma.observability.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "aws.xray")
public class XRayProperties {

    private boolean enabled = true;
    private String samplingRulesPath = "/sampling-rules.json";
    private FilterProperties tracingFilter = new FilterProperties();
    private FilterProperties observabilityFilter = new FilterProperties();

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getSamplingRulesPath() {
        return samplingRulesPath;
    }

    public void setSamplingRulesPath(String samplingRulesPath) {
        this.samplingRulesPath = samplingRulesPath;
    }

    public FilterProperties getTracingFilter() {
        return tracingFilter;
    }

    public void setTracingFilter(FilterProperties tracingFilter) {
        this.tracingFilter = tracingFilter;
    }

    public FilterProperties getObservabilityFilter() {
        return observabilityFilter;
    }

    public void setObservabilityFilter(FilterProperties observabilityFilter) {
        this.observabilityFilter = observabilityFilter;
    }

    public static class FilterProperties {
        private boolean enabled = true;
        private List<String> urlPatterns = List.of("/*");
        private int order = 1;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public List<String> getUrlPatterns() {
            return urlPatterns;
        }

        public void setUrlPatterns(List<String> urlPatterns) {
            this.urlPatterns = urlPatterns;
        }

        public int getOrder() {
            return order;
        }

        public void setOrder(int order) {
            this.order = order;
        }
    }
}