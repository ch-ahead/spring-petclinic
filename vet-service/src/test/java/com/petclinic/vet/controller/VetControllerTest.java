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
package com.petclinic.vet.controller;

import com.petclinic.vet.domain.Vet;
import com.petclinic.vet.domain.Specialty;
import com.petclinic.vet.repository.VetRepository;
import com.petclinic.vet.repository.SpecialtyRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test class for VetController.
 */
@SpringBootTest
@ActiveProfiles("test")
class VetControllerTest {

	@Autowired
	private VetController vetController;

	@Autowired
	private VetRepository vetRepository;

	@Autowired
	private SpecialtyRepository specialtyRepository;

	@Test
	void testGetAllVets() {
		List<Vet> vets = vetController.getAllVets();
		assertThat(vets).isNotNull();
	}

	@Test
	void testGetVetById() {
		// Create a test vet
		Vet vet = new Vet();
		vet.setFirstName("John");
		vet.setLastName("Doe");
		vet = vetRepository.save(vet);

		ResponseEntity<Vet> response = vetController.getVetById(vet.getId());
		
		assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
		assertThat(response.getBody()).isNotNull();
		assertThat(response.getBody().getFirstName()).isEqualTo("John");
		assertThat(response.getBody().getLastName()).isEqualTo("Doe");
	}

	@Test
	void testGetVetByIdNotFound() {
		ResponseEntity<Vet> response = vetController.getVetById(999);
		assertThat(response.getStatusCode().is4xxClientError()).isTrue();
	}

	@Test
	void testGetAllSpecialties() {
		List<Specialty> specialties = vetController.getAllSpecialties();
		assertThat(specialties).isNotNull();
	}
}