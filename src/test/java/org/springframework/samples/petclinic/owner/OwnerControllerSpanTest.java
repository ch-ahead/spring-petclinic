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
package org.springframework.samples.petclinic.owner;

import io.opentelemetry.api.OpenTelemetry;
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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Test class to verify custom spans are created for business operations
 */
@SpringBootTest
@TestPropertySource(properties = { "management.tracing.enabled=true", "spring.application.name=petclinic-test" })
class OwnerControllerSpanTest {

	private MockMvc mockMvc;

	@Autowired
	private WebApplicationContext webApplicationContext;

	@Autowired
	private InMemorySpanExporter spanExporter;

	@BeforeEach
	void setUp() {
		mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
		spanExporter.reset();
	}

	@Test
	void shouldCreateSpanForOwnerFind() throws Exception {
		// When
		mockMvc.perform(get("/owners/1")).andExpect(status().isOk());

		// Then
		List<SpanData> spans = spanExporter.getFinishedSpanItems();

		// Find our custom spans
		List<SpanData> customSpans = spans.stream().filter(span -> span.getName().startsWith("owner.")).toList();

		assertThat(customSpans).isNotEmpty();

		// Verify owner.find span exists
		boolean findSpanExists = customSpans.stream().anyMatch(span -> span.getName().equals("owner.find"));
		assertThat(findSpanExists).isTrue();

		// Verify owner.show span exists
		boolean showSpanExists = customSpans.stream().anyMatch(span -> span.getName().equals("owner.show"));
		assertThat(showSpanExists).isTrue();
	}

	@Test
	void shouldCreateSpanForOwnerCreate() throws Exception {
		// When
		mockMvc
			.perform(post("/owners/new").param("firstName", "Jane")
				.param("lastName", "Smith")
				.param("address", "123 Main St")
				.param("city", "Springfield")
				.param("telephone", "555-1234"))
			.andExpect(status().is3xxRedirection());

		// Then
		List<SpanData> spans = spanExporter.getFinishedSpanItems();

		boolean createSpanExists = spans.stream().anyMatch(span -> span.getName().equals("owner.create"));
		assertThat(createSpanExists).isTrue();
	}

	@Test
	void shouldCreateSpanForOwnerSearch() throws Exception {
		// When
		mockMvc.perform(get("/owners").param("lastName", "Smith")).andExpect(status().isOk());

		// Then
		List<SpanData> spans = spanExporter.getFinishedSpanItems();

		boolean searchSpanExists = spans.stream().anyMatch(span -> span.getName().equals("owner.search"));
		assertThat(searchSpanExists).isTrue();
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