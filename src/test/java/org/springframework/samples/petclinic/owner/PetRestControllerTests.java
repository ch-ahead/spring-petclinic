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
import org.springframework.http.MediaType;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Optional;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Test class for {@link PetRestController}
 *
 * @author Wick Dynex
 */
@WebMvcTest(PetRestController.class)
@DisabledInNativeImage
@DisabledInAotMode
class PetRestControllerTests {

	private static final int TEST_OWNER_ID = 1;

	private static final int TEST_PET_ID = 1;

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private OwnerRepository owners;

	@MockitoBean
	private PetTypeRepository petTypes;

	private ObjectMapper objectMapper;

	@BeforeEach
	void setup() {
		objectMapper = new ObjectMapper();
		objectMapper.registerModule(new JavaTimeModule());

		Owner george = george();
		given(this.owners.findById(TEST_OWNER_ID)).willReturn(Optional.of(george));
		given(this.owners.save(any(Owner.class))).willReturn(george);

		PetType dog = new PetType();
		dog.setId(1);
		dog.setName("dog");
		given(this.petTypes.findById(1)).willReturn(Optional.of(dog));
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
		max.setId(TEST_PET_ID);
		PetType dog = new PetType();
		dog.setId(1);
		dog.setName("dog");
		max.setType(dog);
		max.setName("Max");
		max.setBirthDate(LocalDate.now());
		george.addPet(max);

		Visit visit = new Visit();
		visit.setId(1);
		visit.setDate(LocalDate.now());
		visit.setDescription("Regular checkup");
		max.addVisit(visit);

		return george;
	}

	@Test
	void getOwnerPets() throws Exception {
		mockMvc.perform(get("/api/v1/owners/{ownerId}/pets", TEST_OWNER_ID))
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$", hasSize(1)))
			.andExpect(jsonPath("$[0].name", is("Max")))
			.andExpect(jsonPath("$[0].type.name", is("dog")));
	}

	@Test
	void getOwnerPetById() throws Exception {
		mockMvc.perform(get("/api/v1/owners/{ownerId}/pets/{petId}", TEST_OWNER_ID, TEST_PET_ID))
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.name", is("Max")))
			.andExpect(jsonPath("$.type.name", is("dog")));
	}

	@Test
	void getOwnerPetByIdNotFound() throws Exception {
		mockMvc.perform(get("/api/v1/owners/{ownerId}/pets/{petId}", TEST_OWNER_ID, 999))
			.andExpect(status().isNotFound());
	}

	@Test
	void addPetToOwner() throws Exception {
		Pet newPet = new Pet();
		newPet.setName("Buddy");
		newPet.setBirthDate(LocalDate.now().minusYears(2));

		PetType cat = new PetType();
		cat.setId(2);
		cat.setName("cat");
		newPet.setType(cat);

		mockMvc
			.perform(post("/api/v1/owners/{ownerId}/pets", TEST_OWNER_ID).contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(newPet)))
			.andExpect(status().isCreated())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON));
	}

	@Test
	void updatePet() throws Exception {
		Pet updatedPet = new Pet();
		updatedPet.setName("Updated Max");
		updatedPet.setBirthDate(LocalDate.now().minusYears(1));

		PetType dog = new PetType();
		dog.setId(1);
		dog.setName("dog");
		updatedPet.setType(dog);

		mockMvc
			.perform(put("/api/v1/owners/{ownerId}/pets/{petId}", TEST_OWNER_ID, TEST_PET_ID)
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(updatedPet)))
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON));
	}

	@Test
	void getPetVisits() throws Exception {
		mockMvc.perform(get("/api/v1/owners/{ownerId}/pets/{petId}/visits", TEST_OWNER_ID, TEST_PET_ID))
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$", hasSize(1)))
			.andExpect(jsonPath("$[0].description", is("Regular checkup")));
	}

	@Test
	void addVisitToPet() throws Exception {
		Visit newVisit = new Visit();
		newVisit.setDate(LocalDate.now());
		newVisit.setDescription("Vaccination");

		mockMvc
			.perform(post("/api/v1/owners/{ownerId}/pets/{petId}/visits", TEST_OWNER_ID, TEST_PET_ID)
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(newVisit)))
			.andExpect(status().isCreated())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON));
	}

	@Test
	void getOwnerNotFound() throws Exception {
		when(this.owners.findById(999)).thenReturn(Optional.empty());

		mockMvc.perform(get("/api/v1/owners/{ownerId}/pets", 999)).andExpect(status().isNotFound());
	}

}