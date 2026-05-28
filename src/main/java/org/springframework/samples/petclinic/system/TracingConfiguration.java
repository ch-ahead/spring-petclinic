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
import io.opentelemetry.sdk.resources.Resource;
import io.opentelemetry.sdk.trace.SdkTracerProvider;
import io.opentelemetry.sdk.trace.export.BatchSpanProcessor;
import io.opentelemetry.semconv.ResourceAttributes;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration for OpenTelemetry distributed tracing
 */
@Configuration
@ConditionalOnProperty(name = "management.tracing.enabled", havingValue = "true", matchIfMissing = false)
public class TracingConfiguration {

	@Value("${spring.application.name:petclinic}")
	private String serviceName;

	@Value("${management.otlp.tracing.endpoint:http://localhost:4317}")
	private String otlpEndpoint;

	@Bean
	public OpenTelemetry openTelemetry() {
		Resource resource = Resource.getDefault()
			.merge(Resource.builder().put(ResourceAttributes.SERVICE_NAME, serviceName).build());

		SdkTracerProvider tracerProvider = SdkTracerProvider.builder()
			.addSpanProcessor(
					BatchSpanProcessor.builder(OtlpGrpcSpanExporter.builder().setEndpoint(otlpEndpoint).build())
						.build())
			.setResource(resource)
			.build();

		return OpenTelemetrySdk.builder().setTracerProvider(tracerProvider).build();
	}

	@Bean
	public Tracer tracer(OpenTelemetry openTelemetry) {
		return openTelemetry.getTracer(serviceName);
	}

}