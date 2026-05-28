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

package org.springframework.samples.petclinic;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration test to verify REST API controllers and OpenAPI documentation
 *
 * @author Wick Dynex
 */
@SpringBootTest
@TestPropertySource(locations = "classpath:application-test.properties")
class RestApiIntegrationTest {

	@Autowired
	private WebApplicationContext webApplicationContext;

	private MockMvc mockMvc;

	@Test
	void verifyOwnerRestControllerEndpoints() throws Exception {
		mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();

		// Test API versioning - all endpoints should be under /api/v1
		mockMvc.perform(get("/api/v1/owners"))
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON));

		// Test CRUD operations exist
		mockMvc.perform(get("/api/v1/owners/1"))
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON));

		// Test search functionality
		mockMvc.perform(get("/api/v1/owners/search").param("lastName", "Franklin"))
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON));
	}

	@Test
	void verifyVetRestControllerEndpoints() throws Exception {
		mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();

		// Test API versioning - all endpoints should be under /api/v1
		mockMvc.perform(get("/api/v1/vets"))
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.content").isArray());
	}

	@Test
	void verifyPetRestControllerEndpoints() throws Exception {
		mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();

		// Test API versioning - all endpoints should be under /api/v1
		mockMvc.perform(get("/api/v1/owners/1/pets"))
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON));

		// Test pet visits endpoint
		mockMvc.perform(get("/api/v1/owners/1/pets/1/visits"))
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON));
	}

	@Test
	void verifyOpenApiDocumentationAvailable() throws Exception {
		mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();

		// Test that OpenAPI documentation is available
		mockMvc.perform(get("/v3/api-docs"))
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.openapi").exists())
			.andExpect(jsonPath("$.info").exists())
			.andExpect(jsonPath("$.paths").exists());

		// Test that Swagger UI is available
		mockMvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
	}

	@Test
	void verifyApiVersioningImplemented() throws Exception {
		mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();

		// Verify all REST endpoints use /api/v1 prefix
		mockMvc.perform(get("/api/v1/owners")).andExpect(status().isOk());

		mockMvc.perform(get("/api/v1/vets")).andExpect(status().isOk());

		mockMvc.perform(get("/api/v1/owners/1/pets")).andExpect(status().isOk());

		// Verify endpoints without version prefix don't exist for REST controllers
		mockMvc.perform(get("/owners")).andExpect(status().isOk()); // This is the web
																	// controller, should
																	// still work

		mockMvc.perform(get("/api/owners")).andExpect(status().isNotFound()); // No
																				// version
																				// prefix
																				// should
																				// not
																				// work
	}

	@Test
	void verifyOpenApiDocumentationContainsAllEndpoints() throws Exception {
		mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();

		mockMvc.perform(get("/v3/api-docs"))
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			// Verify Owner endpoints
			.andExpect(jsonPath("$.paths['/api/v1/owners']").exists())
			.andExpect(jsonPath("$.paths['/api/v1/owners/{id}']").exists())
			.andExpect(jsonPath("$.paths['/api/v1/owners/search']").exists())
			// Verify Vet endpoints
			.andExpect(jsonPath("$.paths['/api/v1/vets']").exists())
			// Verify Pet endpoints
			.andExpect(jsonPath("$.paths['/api/v1/owners/{ownerId}/pets']").exists())
			.andExpect(jsonPath("$.paths['/api/v1/owners/{ownerId}/pets/{petId}']").exists())
			.andExpect(jsonPath("$.paths['/api/v1/owners/{ownerId}/pets/{petId}/visits']").exists())
			// Verify tags are present
			.andExpect(jsonPath("$.tags").isArray())
			.andExpect(jsonPath("$.tags[*].name", hasItems("Owner", "Veterinarian", "Pet")));
	}

}