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
package com.petclinic.vet.domain;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test class for Vet domain object.
 */
class VetTest {

	@Test
	void testVetCreation() {
		Vet vet = new Vet();
		vet.setFirstName("John");
		vet.setLastName("Doe");
		
		assertThat(vet.getFirstName()).isEqualTo("John");
		assertThat(vet.getLastName()).isEqualTo("Doe");
		assertThat(vet.getNrOfSpecialties()).isEqualTo(0);
	}

	@Test
	void testAddSpecialty() {
		Vet vet = new Vet();
		Specialty specialty = new Specialty();
		specialty.setName("Cardiology");
		
		vet.addSpecialty(specialty);
		
		assertThat(vet.getNrOfSpecialties()).isEqualTo(1);
		assertThat(vet.getSpecialties()).hasSize(1);
		assertThat(vet.getSpecialties().get(0).getName()).isEqualTo("Cardiology");
	}

	@Test
	void testMultipleSpecialties() {
		Vet vet = new Vet();
		
		Specialty cardiology = new Specialty();
		cardiology.setName("Cardiology");
		
		Specialty surgery = new Specialty();
		surgery.setName("Surgery");
		
		vet.addSpecialty(cardiology);
		vet.addSpecialty(surgery);
		
		assertThat(vet.getNrOfSpecialties()).isEqualTo(2);
		assertThat(vet.getSpecialties()).hasSize(2);
	}

	@Test
	void testSpecialtiesAreSorted() {
		Vet vet = new Vet();
		
		Specialty surgery = new Specialty();
		surgery.setName("Surgery");
		
		Specialty cardiology = new Specialty();
		cardiology.setName("Cardiology");
		
		// Add in reverse alphabetical order
		vet.addSpecialty(surgery);
		vet.addSpecialty(cardiology);
		
		// Should be sorted alphabetically
		assertThat(vet.getSpecialties().get(0).getName()).isEqualTo("Cardiology");
		assertThat(vet.getSpecialties().get(1).getName()).isEqualTo("Surgery");
	}
}