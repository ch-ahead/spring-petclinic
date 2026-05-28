package org.springframework.samples.petclinic.system;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * Configuration for structured logging with correlation IDs. Provides JSON logging format
 * and correlation ID propagation across requests.
 */
@Configuration
public class LoggingConfiguration {

	private static final Logger logger = LoggerFactory.getLogger(LoggingConfiguration.class);

	/**
	 * Registers the correlation ID filter to ensure all requests have correlation IDs.
	 */
	@Bean
	public FilterRegistrationBean<CorrelationIdFilter> correlationIdFilter() {
		FilterRegistrationBean<CorrelationIdFilter> registrationBean = new FilterRegistrationBean<>();
		registrationBean.setFilter(new CorrelationIdFilter());
		registrationBean.addUrlPatterns("/*");
		registrationBean.setOrder(Ordered.HIGHEST_PRECEDENCE);
		return registrationBean;
	}

	/**
	 * Filter that generates and manages correlation IDs for request tracing.
	 */
	public static class CorrelationIdFilter extends OncePerRequestFilter {

		private static final String CORRELATION_ID_HEADER = "X-Correlation-ID";

		private static final String CORRELATION_ID_MDC_KEY = "correlationId";

		private static final Logger logger = LoggerFactory.getLogger(CorrelationIdFilter.class);

		@Override
		protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
				FilterChain filterChain) throws ServletException, IOException {

			String correlationId = extractCorrelationId(request);

			try {
				// Set correlation ID in MDC for logging
				MDC.put(CORRELATION_ID_MDC_KEY, correlationId);

				// Add correlation ID to response headers
				response.setHeader(CORRELATION_ID_HEADER, correlationId);

				// Log request start with sanitized data
				logRequest(request, correlationId);

				// Continue with the filter chain
				filterChain.doFilter(request, response);

				// Log response
				logResponse(response, correlationId);

			}
			finally {
				// Always clear MDC to prevent memory leaks
				MDC.clear();
			}
		}

		private String extractCorrelationId(HttpServletRequest request) {
			// Try to get correlation ID from header first
			String correlationId = request.getHeader(CORRELATION_ID_HEADER);

			if (correlationId == null || correlationId.trim().isEmpty()) {
				// Generate new correlation ID if not present
				correlationId = UUID.randomUUID().toString();
			}

			return correlationId;
		}

		private void logRequest(HttpServletRequest request, String correlationId) {
			String method = request.getMethod();
			String uri = request.getRequestURI();
			String queryString = sanitizeQueryString(request.getQueryString());
			String userAgent = request.getHeader("User-Agent");
			String remoteAddr = getClientIpAddress(request);

			logger.info("Request started: {} {} {} - User-Agent: {} - IP: {} - CorrelationId: {}", method, uri,
					queryString != null ? "?" + queryString : "", userAgent, remoteAddr, correlationId);
		}

		private void logResponse(HttpServletResponse response, String correlationId) {
			int status = response.getStatus();
			logger.info("Request completed: Status {} - CorrelationId: {}", status, correlationId);
		}

		private String sanitizeQueryString(String queryString) {
			if (queryString == null) {
				return null;
			}

			// Remove sensitive parameters (passwords, tokens, etc.)
			return queryString.replaceAll("(?i)(password|token|secret|key)=[^&]*", "$1=***");
		}

		private String getClientIpAddress(HttpServletRequest request) {
			String xForwardedFor = request.getHeader("X-Forwarded-For");
			if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
				return xForwardedFor.split(",")[0].trim();
			}

			String xRealIp = request.getHeader("X-Real-IP");
			if (xRealIp != null && !xRealIp.isEmpty()) {
				return xRealIp;
			}

			return request.getRemoteAddr();
		}

	}

}