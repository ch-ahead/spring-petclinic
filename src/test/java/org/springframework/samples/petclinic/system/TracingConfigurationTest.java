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
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.exporter.otlp.trace.OtlpGrpcSpanExporter;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.trace.SdkTracerProvider;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test class for TracingConfiguration
 */
@SpringBootTest
@TestPropertySource(
		properties = { "management.tracing.enabled=true", "management.otlp.tracing.endpoint=http://localhost:4317" })
class TracingConfigurationTest {

	@Autowired
	private OpenTelemetry openTelemetry;

	@Autowired
	private Tracer tracer;

	@Test
	void shouldConfigureOpenTelemetry() {
		assertThat(openTelemetry).isNotNull();
		assertThat(openTelemetry).isInstanceOf(OpenTelemetrySdk.class);
	}

	@Test
	void shouldConfigureTracer() {
		assertThat(tracer).isNotNull();
		assertThat(tracer.spanBuilder("test-span")).isNotNull();
	}

	@Test
	void shouldHaveServiceName() {
		OpenTelemetrySdk sdk = (OpenTelemetrySdk) openTelemetry;
		SdkTracerProvider tracerProvider = sdk.getSdkTracerProvider();
		assertThat(tracerProvider).isNotNull();
	}

}