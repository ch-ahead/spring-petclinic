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
package com.petclinic.pet;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.petclinic.pet.domain.Pet;
import com.petclinic.pet.domain.PetType;
import com.petclinic.pet.domain.Visit;

/**
 * Basic functionality test to verify core domain objects work correctly.
 *
 * @author PetClinic Team
 */
class BasicFunctionalityTest {

	@Test
	void testPetServiceMicroserviceStructure() {
		// Test Pet entity
		Pet pet = new Pet();
		pet.setName("Fluffy");
		pet.setBirthDate(LocalDate.of(2020, 1, 1));
		pet.setOwnerId(1);

		PetType petType = new PetType();
		petType.setName("Dog");
		pet.setType(petType);

		assertThat(pet.getName()).isEqualTo("Fluffy");
		assertThat(pet.getOwnerId()).isEqualTo(1);
		assertThat(pet.getType().getName()).isEqualTo("Dog");

		// Test Visit entity with vet reference
		Visit visit = new Visit();
		visit.setDescription("Annual checkup");
		visit.setVetId(1);
		pet.addVisit(visit);

		assertThat(pet.getVisits()).hasSize(1);
		assertThat(visit.getVetId()).isEqualTo(1);
		assertThat(visit.getDescription()).isEqualTo("Annual checkup");
	}

	@Test
	void testCrossServiceReferences() {
		// Test that Pet has owner reference for cross-service communication
		Pet pet = new Pet();
		pet.setOwnerId(123);
		assertThat(pet.getOwnerId()).isEqualTo(123);

		// Test that Visit has vet reference for cross-service communication
		Visit visit = new Visit();
		visit.setVetId(456);
		assertThat(visit.getVetId()).isEqualTo(456);
	}

}