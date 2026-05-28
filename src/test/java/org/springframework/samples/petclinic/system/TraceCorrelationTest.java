/*
 * Copyright 2012-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.springframework.samples.petclinic.system;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.Tracer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test class to verify trace correlation IDs are propagated in logs
 */
@SpringBootTest
@TestPropertySource(properties = { "management.tracing.enabled=true", "spring.application.name=petclinic-test",
		"logging.pattern.level=%5p [${spring.application.name:},%X{traceId:-},%X{spanId:-}]" })
class TraceCorrelationTest {

	@Autowired
	private Tracer tracer;

	private ListAppender<ILoggingEvent> listAppender;

	private Logger logger;

	@BeforeEach
	void setUp() {
		logger = (Logger) LoggerFactory.getLogger(TraceCorrelationTest.class);
		listAppender = new ListAppender<>();
		listAppender.start();
		logger.addAppender(listAppender);
	}

	@AfterEach
	void tearDown() {
		logger.detachAppender(listAppender);
		MDC.clear();
	}

	@Test
	void shouldPropagateTraceIdInLogs() {
		// Create a span and make it current
		Span span = tracer.spanBuilder("test-operation").startSpan();

		try (var scope = span.makeCurrent()) {
			// Log a message within the span context
			logger.info("Test log message within span");

			// Verify trace ID is in MDC
			String traceId = MDC.get("traceId");
			String spanId = MDC.get("spanId");

			assertThat(traceId).isNotNull().isNotEmpty().doesNotContain("-");
			assertThat(spanId).isNotNull().isNotEmpty().doesNotContain("-");

			// Verify the log message contains trace information
			List<ILoggingEvent> logEvents = listAppender.list;
			assertThat(logEvents).hasSize(1);

			ILoggingEvent logEvent = logEvents.get(0);
			assertThat(logEvent.getMessage()).isEqualTo("Test log message within span");
			assertThat(logEvent.getMDCPropertyMap()).containsKey("traceId");
			assertThat(logEvent.getMDCPropertyMap()).containsKey("spanId");
			assertThat(logEvent.getMDCPropertyMap().get("traceId")).isEqualTo(traceId);
			assertThat(logEvent.getMDCPropertyMap().get("spanId")).isEqualTo(spanId);

		}
		finally {
			span.end();
		}
	}

	@Test
	void shouldHaveEmptyTraceIdWhenNoActiveSpan() {
		// Log a message without an active span
		logger.info("Test log message without span");

		// Verify trace ID is empty or default value
		String traceId = MDC.get("traceId");
		String spanId = MDC.get("spanId");

		// Should be null or empty when no active span
		assertThat(traceId).isNullOrEmpty();
		assertThat(spanId).isNullOrEmpty();

		// Verify the log message
		List<ILoggingEvent> logEvents = listAppender.list;
		assertThat(logEvents).hasSize(1);

		ILoggingEvent logEvent = logEvents.get(0);
		assertThat(logEvent.getMessage()).isEqualTo("Test log message without span");
	}

	@Test
	void shouldMaintainTraceContextAcrossNestedOperations() {
		Span parentSpan = tracer.spanBuilder("parent-operation").startSpan();

		try (var parentScope = parentSpan.makeCurrent()) {
			logger.info("Parent operation log");
			String parentTraceId = MDC.get("traceId");
			String parentSpanId = MDC.get("spanId");

			Span childSpan = tracer.spanBuilder("child-operation").startSpan();
			try (var childScope = childSpan.makeCurrent()) {
				logger.info("Child operation log");
				String childTraceId = MDC.get("traceId");
				String childSpanId = MDC.get("spanId");

				// Trace ID should be the same, span ID should be different
				assertThat(childTraceId).isEqualTo(parentTraceId);
				assertThat(childSpanId).isNotEqualTo(parentSpanId);

			}
			finally {
				childSpan.end();
			}

			// Back to parent context
			logger.info("Back to parent operation log");
			assertThat(MDC.get("traceId")).isEqualTo(parentTraceId);
			assertThat(MDC.get("spanId")).isEqualTo(parentSpanId);

		}
		finally {
			parentSpan.end();
		}

		// Verify all log messages were captured
		List<ILoggingEvent> logEvents = listAppender.list;
		assertThat(logEvents).hasSize(3);
		assertThat(logEvents.get(0).getMessage()).isEqualTo("Parent operation log");
		assertThat(logEvents.get(1).getMessage()).isEqualTo("Child operation log");
		assertThat(logEvents.get(2).getMessage()).isEqualTo("Back to parent operation log");
	}

}