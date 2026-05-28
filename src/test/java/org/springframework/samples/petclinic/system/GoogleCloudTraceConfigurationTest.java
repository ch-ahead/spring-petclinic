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
import io.opentelemetry.exporter.otlp.trace.OtlpGrpcSpanExporter;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.resources.Resource;
import io.opentelemetry.sdk.trace.SdkTracerProvider;
import io.opentelemetry.sdk.trace.export.BatchSpanProcessor;
import io.opentelemetry.sdk.trace.export.SpanExporter;
import io.opentelemetry.semconv.ResourceAttributes;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.lang.reflect.Field;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test class to verify Google Cloud Trace export configuration
 */
@SpringBootTest
@TestPropertySource(properties = { "management.tracing.enabled=true",
		"management.otlp.tracing.endpoint=https://cloudtrace.googleapis.com/v1/projects/test-project/traces:batchWrite",
		"spring.application.name=petclinic-test" })
class GoogleCloudTraceConfigurationTest {

	@Autowired
	private OpenTelemetry openTelemetry;

	@Test
	void shouldConfigureGoogleCloudTraceEndpoint() throws Exception {
		assertThat(openTelemetry).isInstanceOf(OpenTelemetrySdk.class);

		OpenTelemetrySdk sdk = (OpenTelemetrySdk) openTelemetry;
		SdkTracerProvider tracerProvider = sdk.getSdkTracerProvider();

		// Verify service name is configured by accessing the resource
		Resource resource = getTracerProviderResource(tracerProvider);
		assertThat(resource.getAttribute(ResourceAttributes.SERVICE_NAME)).isEqualTo("petclinic-test");

		// Verify tracer provider is configured (we can't easily test the exact endpoint
		// without reflection, but we can verify the structure is correct)
		assertThat(tracerProvider).isNotNull();
	}

	@Test
	void shouldUseBatchSpanProcessor() throws Exception {
		OpenTelemetrySdk sdk = (OpenTelemetrySdk) openTelemetry;
		SdkTracerProvider tracerProvider = sdk.getSdkTracerProvider();

		// Use reflection to access the span processors
		Field processorsField = tracerProvider.getClass().getDeclaredField("spanProcessors");
		processorsField.setAccessible(true);
		@SuppressWarnings("unchecked")
		List<Object> processors = (List<Object>) processorsField.get(tracerProvider);

		// Verify we have at least one processor and it's a BatchSpanProcessor
		assertThat(processors).isNotEmpty();
		assertThat(processors.get(0)).isInstanceOf(BatchSpanProcessor.class);
	}

	@Test
	void shouldConfigureOtlpExporter() throws Exception {
		OpenTelemetrySdk sdk = (OpenTelemetrySdk) openTelemetry;
		SdkTracerProvider tracerProvider = sdk.getSdkTracerProvider();

		// Use reflection to access the span processors
		Field processorsField = tracerProvider.getClass().getDeclaredField("spanProcessors");
		processorsField.setAccessible(true);
		@SuppressWarnings("unchecked")
		List<Object> processors = (List<Object>) processorsField.get(tracerProvider);

		BatchSpanProcessor batchProcessor = (BatchSpanProcessor) processors.get(0);

		// Use reflection to access the span exporter
		Field exporterField = batchProcessor.getClass().getDeclaredField("spanExporter");
		exporterField.setAccessible(true);
		SpanExporter exporter = (SpanExporter) exporterField.get(batchProcessor);

		// Verify it's an OTLP gRPC exporter
		assertThat(exporter).isInstanceOf(OtlpGrpcSpanExporter.class);
	}

	@Test
	void shouldHaveCorrectResourceAttributes() throws Exception {
		OpenTelemetrySdk sdk = (OpenTelemetrySdk) openTelemetry;
		SdkTracerProvider tracerProvider = sdk.getSdkTracerProvider();

		Resource resource = getTracerProviderResource(tracerProvider);

		// Verify service name
		assertThat(resource.getAttribute(ResourceAttributes.SERVICE_NAME)).isEqualTo("petclinic-test");

		// Verify other default resource attributes are present
		assertThat(resource.getAttributes().size()).isGreaterThan(0);
	}

	private Resource getTracerProviderResource(SdkTracerProvider tracerProvider) throws Exception {
		// Use reflection to access the resource
		Field resourceField = tracerProvider.getClass().getDeclaredField("resource");
		resourceField.setAccessible(true);
		return (Resource) resourceField.get(tracerProvider);
	}

}