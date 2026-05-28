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

package org.springframework.samples.petclinic.vet;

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

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Test class for {@link VetRestController}
 *
 * @author Wick Dynex
 */
@WebMvcTest(VetRestController.class)
@DisabledInNativeImage
@DisabledInAotMode
class VetRestControllerTests {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private VetRepository vets;

	private Vet james() {
		Vet james = new Vet();
		james.setId(1);
		james.setFirstName("James");
		james.setLastName("Carter");

		Specialty radiology = new Specialty();
		radiology.setId(1);
		radiology.setName("radiology");
		james.addSpecialty(radiology);

		return james;
	}

	private Vet helen() {
		Vet helen = new Vet();
		helen.setId(2);
		helen.setFirstName("Helen");
		helen.setLastName("Leary");

		Specialty surgery = new Specialty();
		surgery.setId(2);
		surgery.setName("surgery");
		helen.addSpecialty(surgery);

		return helen;
	}

	@BeforeEach
	void setup() {
		given(this.vets.findAll()).willReturn(List.of(james(), helen()));
		given(this.vets.findAll(any(Pageable.class))).willReturn(new PageImpl<>(List.of(james(), helen())));
	}

	@Test
	void getAllVets() throws Exception {
		mockMvc.perform(get("/api/v1/vets"))
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.content", hasSize(2)))
			.andExpect(jsonPath("$.content[0].firstName", is("James")))
			.andExpect(jsonPath("$.content[0].lastName", is("Carter")))
			.andExpect(jsonPath("$.content[1].firstName", is("Helen")))
			.andExpect(jsonPath("$.content[1].lastName", is("Leary")));
	}

	@Test
	void getAllVetsWithSpecialties() throws Exception {
		mockMvc.perform(get("/api/v1/vets"))
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.content[0].specialties", hasSize(1)))
			.andExpect(jsonPath("$.content[0].specialties[0].name", is("radiology")))
			.andExpect(jsonPath("$.content[1].specialties", hasSize(1)))
			.andExpect(jsonPath("$.content[1].specialties[0].name", is("surgery")));
	}

}