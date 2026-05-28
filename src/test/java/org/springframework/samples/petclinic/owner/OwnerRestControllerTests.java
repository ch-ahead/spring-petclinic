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

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledInNativeImage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Test class for {@link OwnerRestController}
 *
 * @author Wick Dynex
 */
@WebMvcTest(OwnerRestController.class)
@DisabledInNativeImage
@DisabledInAotMode
class OwnerRestControllerTests {

	private static final int TEST_OWNER_ID = 1;

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private OwnerRepository owners;

	private ObjectMapper objectMapper;

	@BeforeEach
	void setup() {
		objectMapper = new ObjectMapper();
		objectMapper.registerModule(new JavaTimeModule());

		Owner george = george();
		given(this.owners.findByLastNameStartingWith(eq("Franklin"), any(Pageable.class)))
			.willReturn(new PageImpl<>(List.of(george)));
		given(this.owners.findById(TEST_OWNER_ID)).willReturn(Optional.of(george));
		given(this.owners.save(any(Owner.class))).willReturn(george);
	}

	private Owner george() {
		Owner george = new Owner();
		george.setId(TEST_OWNER_ID);
		george.setFirstName("George");
		george.setLastName("Franklin");
		george.setAddress("110 W. Liberty St.");
		george.setCity("Madison");
		george.setTelephone("6085551023");
		Pet max = new Pet();
		PetType dog = new PetType();
		dog.setName("dog");
		max.setType(dog);
		max.setName("Max");
		max.setBirthDate(LocalDate.now());
		george.addPet(max);
		max.setId(1);
		return george;
	}

	@Test
	void getAllOwners() throws Exception {
		Page<Owner> owners = new PageImpl<>(List.of(george()));
		when(this.owners.findAll(any(Pageable.class))).thenReturn(owners);

		mockMvc.perform(get("/api/v1/owners"))
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.content", hasSize(1)))
			.andExpect(jsonPath("$.content[0].firstName", is("George")))
			.andExpect(jsonPath("$.content[0].lastName", is("Franklin")));
	}

	@Test
	void getOwnerById() throws Exception {
		mockMvc.perform(get("/api/v1/owners/{id}", TEST_OWNER_ID))
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.firstName", is("George")))
			.andExpect(jsonPath("$.lastName", is("Franklin")))
			.andExpect(jsonPath("$.address", is("110 W. Liberty St.")))
			.andExpect(jsonPath("$.city", is("Madison")))
			.andExpect(jsonPath("$.telephone", is("6085551023")));
	}

	@Test
	void getOwnerByIdNotFound() throws Exception {
		when(this.owners.findById(999)).thenReturn(Optional.empty());

		mockMvc.perform(get("/api/v1/owners/{id}", 999)).andExpect(status().isNotFound());
	}

	@Test
	void createOwner() throws Exception {
		Owner newOwner = new Owner();
		newOwner.setFirstName("John");
		newOwner.setLastName("Doe");
		newOwner.setAddress("123 Main St.");
		newOwner.setCity("Springfield");
		newOwner.setTelephone("5551234567");

		mockMvc
			.perform(post("/api/v1/owners").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(newOwner)))
			.andExpect(status().isCreated())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.firstName", is("George")))
			.andExpect(jsonPath("$.lastName", is("Franklin")));
	}

	@Test
	void createOwnerWithValidationErrors() throws Exception {
		Owner invalidOwner = new Owner();
		invalidOwner.setFirstName("John");
		// Missing required fields

		mockMvc
			.perform(post("/api/v1/owners").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(invalidOwner)))
			.andExpect(status().isBadRequest());
	}

	@Test
	void updateOwner() throws Exception {
		Owner updatedOwner = new Owner();
		updatedOwner.setFirstName("Updated George");
		updatedOwner.setLastName("Franklin");
		updatedOwner.setAddress("110 W. Liberty St.");
		updatedOwner.setCity("Madison");
		updatedOwner.setTelephone("6085551023");

		mockMvc
			.perform(put("/api/v1/owners/{id}", TEST_OWNER_ID).contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(updatedOwner)))
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.firstName", is("George")));
	}

	@Test
	void updateOwnerNotFound() throws Exception {
		when(this.owners.findById(999)).thenReturn(Optional.empty());

		Owner updatedOwner = new Owner();
		updatedOwner.setFirstName("John");
		updatedOwner.setLastName("Doe");
		updatedOwner.setAddress("123 Main St.");
		updatedOwner.setCity("Springfield");
		updatedOwner.setTelephone("5551234567");

		mockMvc
			.perform(put("/api/v1/owners/{id}", 999).contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(updatedOwner)))
			.andExpect(status().isNotFound());
	}

	@Test
	void deleteOwner() throws Exception {
		doNothing().when(this.owners).deleteById(TEST_OWNER_ID);

		mockMvc.perform(delete("/api/v1/owners/{id}", TEST_OWNER_ID)).andExpect(status().isNoContent());
	}

	@Test
	void searchOwnersByLastName() throws Exception {
		Page<Owner> owners = new PageImpl<>(List.of(george()));
		when(this.owners.findByLastNameStartingWith(anyString(), any(Pageable.class))).thenReturn(owners);

		mockMvc.perform(get("/api/v1/owners/search").param("lastName", "Franklin"))
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.content", hasSize(1)))
			.andExpect(jsonPath("$.content[0].lastName", is("Franklin")));
	}

}