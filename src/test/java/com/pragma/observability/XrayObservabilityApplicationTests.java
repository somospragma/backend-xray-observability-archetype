package com.pragma.observability;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import com.pragma.observability.filters.HttpObservabilityFilter;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import jakarta.servlet.FilterChain;

import java.util.Objects;

@SpringBootTest
class XrayObservabilityApplicationTests {

	@Test
	void contextLoads() {
	}

    @Test
    void shouldGenerateTransactionIdWhenMissing() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        HttpObservabilityFilter filter = new HttpObservabilityFilter();

        filter.doFilter(request, response, chain);

        assertNotNull(request.getAttribute("transaction_id"));
        assertTrue(((String) Objects.requireNonNull(request.getAttribute("transaction_id"))).matches(
                "^[0-9a-fA-F-]{36}$"
        ));
    }
}
