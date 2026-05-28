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

import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.testing.exporter.InMemorySpanExporter;
import io.opentelemetry.sdk.trace.SdkTracerProvider;
import io.opentelemetry.sdk.trace.data.SpanData;
import io.opentelemetry.sdk.trace.export.SimpleSpanProcessor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.TestPropertySource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration test for OpenTelemetry tracing functionality
 */
@SpringBootTest
@TestPropertySource(properties = { "management.tracing.enabled=true", "spring.application.name=petclinic-test" })
class OpenTelemetryIntegrationTest {

	@Autowired
	private OpenTelemetry openTelemetry;

	@Autowired
	private Tracer tracer;

	@Autowired
	private InMemorySpanExporter spanExporter;

	@BeforeEach
	void setUp() {
		spanExporter.reset();
	}

	@Test
	void shouldCreateAndExportSpans() {
		// Create a test span
		Span span = tracer.spanBuilder("test-operation").setAttribute("test.attribute", "test-value").startSpan();

		span.addEvent("test-event");
		span.end();

		// Verify span was exported
		List<SpanData> spans = spanExporter.getFinishedSpanItems();
		assertThat(spans).hasSize(1);

		SpanData spanData = spans.get(0);
		assertThat(spanData.getName()).isEqualTo("test-operation");
		assertThat(spanData.getAttributes().get(io.opentelemetry.api.common.AttributeKey.stringKey("test.attribute")))
			.isEqualTo("test-value");
		assertThat(spanData.getEvents()).hasSize(1);
		assertThat(spanData.getEvents().get(0).getName()).isEqualTo("test-event");
	}

	@Test
	void shouldHaveCorrectServiceName() {
		Span span = tracer.spanBuilder("service-name-test").startSpan();
		span.end();

		List<SpanData> spans = spanExporter.getFinishedSpanItems();
		assertThat(spans).hasSize(1);

		SpanData spanData = spans.get(0);
		assertThat(spanData.getResource().getAttribute(io.opentelemetry.semconv.ResourceAttributes.SERVICE_NAME))
			.isEqualTo("petclinic-test");
	}

	@Test
	void shouldSupportNestedSpans() {
		Span parentSpan = tracer.spanBuilder("parent-operation").startSpan();

		try (var scope = parentSpan.makeCurrent()) {
			Span childSpan = tracer.spanBuilder("child-operation").startSpan();
			childSpan.end();
		}
		finally {
			parentSpan.end();
		}

		List<SpanData> spans = spanExporter.getFinishedSpanItems();
		assertThat(spans).hasSize(2);

		// Find parent and child spans
		SpanData childSpan = spans.stream()
			.filter(span -> span.getName().equals("child-operation"))
			.findFirst()
			.orElseThrow();

		SpanData parentSpan2 = spans.stream()
			.filter(span -> span.getName().equals("parent-operation"))
			.findFirst()
			.orElseThrow();

		// Verify parent-child relationship
		assertThat(childSpan.getParentSpanId()).isEqualTo(parentSpan2.getSpanId());
	}

	@TestConfiguration
	static class TestTracingConfiguration {

		@Bean
		@Primary
		public InMemorySpanExporter inMemorySpanExporter() {
			return InMemorySpanExporter.create();
		}

		@Bean
		@Primary
		public OpenTelemetry testOpenTelemetry(InMemorySpanExporter spanExporter) {
			return OpenTelemetrySdk.builder()
				.setTracerProvider(
						SdkTracerProvider.builder().addSpanProcessor(SimpleSpanProcessor.create(spanExporter)).build())
				.build();
		}

	}

}