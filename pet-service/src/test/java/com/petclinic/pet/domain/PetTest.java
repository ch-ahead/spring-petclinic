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
package com.petclinic.pet.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

/**
 * Test class for Pet domain entity.
 *
 * @author PetClinic Team
 */
class PetTest {

	@Test
	void testPetCreation() {
		Pet pet = new Pet();
		pet.setName("Fluffy");
		pet.setBirthDate(LocalDate.of(2020, 1, 1));
		pet.setOwnerId(1);

		assertThat(pet.getName()).isEqualTo("Fluffy");
		assertThat(pet.getBirthDate()).isEqualTo(LocalDate.of(2020, 1, 1));
		assertThat(pet.getOwnerId()).isEqualTo(1);
		assertThat(pet.isNew()).isTrue();
	}

	@Test
	void testPetWithType() {
		Pet pet = new Pet();
		PetType petType = new PetType();
		petType.setName("Dog");

		pet.setType(petType);

		assertThat(pet.getType()).isEqualTo(petType);
		assertThat(pet.getType().getName()).isEqualTo("Dog");
	}

	@Test
	void testPetVisits() {
		Pet pet = new Pet();
		Visit visit1 = new Visit();
		visit1.setDescription("Checkup");
		Visit visit2 = new Visit();
		visit2.setDescription("Vaccination");

		pet.addVisit(visit1);
		pet.addVisit(visit2);

		assertThat(pet.getVisits()).hasSize(2);
		assertThat(pet.getVisits()).contains(visit1, visit2);
	}

}