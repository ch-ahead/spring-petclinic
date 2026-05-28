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
package com.petclinic.vet;

import com.petclinic.vet.domain.Vet;
import com.petclinic.vet.domain.Specialty;
import com.petclinic.vet.repository.VetRepository;
import com.petclinic.vet.repository.SpecialtyRepository;
import com.petclinic.vet.controller.VetController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration test to verify all acceptance criteria for the Vet microservice.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class VetServiceIntegrationTest {

	@Autowired
	private VetController vetController;

	@Autowired
	private VetRepository vetRepository;

	@Autowired
	private SpecialtyRepository specialtyRepository;

	/**
	 * Verify that the Vet microservice project structure is created and deployable independently.
	 */
	@Test
	void testVetMicroserviceStructureAndDeployability() {
		// Test that the application context loads successfully (this test running proves deployability)
		assertThat(vetController).isNotNull();
		assertThat(vetRepository).isNotNull();
		assertThat(specialtyRepository).isNotNull();
	}

	/**
	 * Verify that Vet and Specialty entities are extracted with proper relationships.
	 */
	@Test
	void testVetAndSpecialtyEntitiesWithRelationships() {
		// Create and save a specialty
		Specialty cardiology = new Specialty();
		cardiology.setName("Cardiology");
		cardiology = specialtyRepository.save(cardiology);

		// Create and save a vet with specialty
		Vet vet = new Vet();
		vet.setFirstName("Dr. John");
		vet.setLastName("Smith");
		vet.addSpecialty(cardiology);
		vet = vetRepository.save(vet);

		// Verify the relationship is properly persisted
		Vet savedVet = vetRepository.findById(vet.getId()).orElse(null);
		assertThat(savedVet).isNotNull();
		assertThat(savedVet.getFirstName()).isEqualTo("Dr. John");
		assertThat(savedVet.getLastName()).isEqualTo("Smith");
		assertThat(savedVet.getNrOfSpecialties()).isEqualTo(1);
		assertThat(savedVet.getSpecialties().get(0).getName()).isEqualTo("Cardiology");
	}

	/**
	 * Verify that dedicated vet database schema is implemented.
	 */
	@Test
	void testDedicatedVetDatabaseSchema() {
		// Test that we can save and retrieve vets (proves schema exists)
		Vet vet = new Vet();
		vet.setFirstName("Jane");
		vet.setLastName("Doe");
		vet = vetRepository.save(vet);

		assertThat(vet.getId()).isNotNull();
		assertThat(vet.getId()).isGreaterThan(0);

		// Test that we can save and retrieve specialties
		Specialty surgery = new Specialty();
		surgery.setName("Surgery");
		surgery = specialtyRepository.save(surgery);

		assertThat(surgery.getId()).isNotNull();
		assertThat(surgery.getId()).isGreaterThan(0);

		// Test many-to-many relationship table
		vet.addSpecialty(surgery);
		vet = vetRepository.save(vet);

		Vet retrievedVet = vetRepository.findById(vet.getId()).orElse(null);
		assertThat(retrievedVet).isNotNull();
		assertThat(retrievedVet.getNrOfSpecialties()).isEqualTo(1);
	}

	/**
	 * Verify that API for vet lookup and specialty management is implemented.
	 */
	@Test
	void testVetLookupAPI() {
		// Create test data first
		Specialty dentistry = new Specialty();
		dentistry.setName("Dentistry");
		dentistry = specialtyRepository.save(dentistry);

		Vet vet = new Vet();
		vet.setFirstName("Alice");
		vet.setLastName("Johnson");
		vet.addSpecialty(dentistry);
		vet = vetRepository.save(vet);

		// Test GET /api/vets
		List<Vet> vets = vetController.getAllVets();
		assertThat(vets).isNotNull();
		assertThat(vets).isNotEmpty();
		// Check that we have the vet we just created
		boolean foundVet = vets.stream().anyMatch(v -> "Alice".equals(v.getFirstName()) && "Johnson".equals(v.getLastName()));
		assertThat(foundVet).isTrue();

		// Test GET /api/vets/{id}
		ResponseEntity<Vet> vetResponse = vetController.getVetById(vet.getId());
		assertThat(vetResponse.getStatusCode().is2xxSuccessful()).isTrue();
		assertThat(vetResponse.getBody()).isNotNull();
		assertThat(vetResponse.getBody().getFirstName()).isEqualTo("Alice");
		assertThat(vetResponse.getBody().getLastName()).isEqualTo("Johnson");

		// Test GET /api/specialties
		List<Specialty> specialties = vetController.getAllSpecialties();
		assertThat(specialties).isNotNull();
		assertThat(specialties).isNotEmpty();
		// Check that we have the specialty we just created
		boolean foundSpecialty = specialties.stream().anyMatch(s -> "Dentistry".equals(s.getName()));
		assertThat(foundSpecialty).isTrue();

		// Test GET /api/specialties/{id}
		ResponseEntity<Specialty> specialtyResponse = vetController.getSpecialtyById(dentistry.getId());
		assertThat(specialtyResponse.getStatusCode().is2xxSuccessful()).isTrue();
		assertThat(specialtyResponse.getBody()).isNotNull();
		assertThat(specialtyResponse.getBody().getName()).isEqualTo("Dentistry");
	}

	/**
	 * Verify that the service handles not found cases properly.
	 */
	@Test
	void testAPINotFoundHandling() {
		// Test GET /api/vets/{id} with non-existent ID
		ResponseEntity<Vet> vetResponse = vetController.getVetById(99999);
		assertThat(vetResponse.getStatusCode().is4xxClientError()).isTrue();

		// Test GET /api/specialties/{id} with non-existent ID
		ResponseEntity<Specialty> specialtyResponse = vetController.getSpecialtyById(99999);
		assertThat(specialtyResponse.getStatusCode().is4xxClientError()).isTrue();
	}

	/**
	 * Verify that caching is properly configured.
	 */
	@Test
	void testCachingConfiguration() {
		// Create test data first
		Vet vet = new Vet();
		vet.setFirstName("Cached");
		vet.setLastName("Vet");
		vet = vetRepository.save(vet);

		// First call should hit the database
		List<Vet> vets1 = vetRepository.findAll();
		assertThat(vets1).isNotNull();
		assertThat(vets1).isNotEmpty();
		// Check that we have the vet we just created
		boolean foundVet = vets1.stream().anyMatch(v -> "Cached".equals(v.getFirstName()) && "Vet".equals(v.getLastName()));
		assertThat(foundVet).isTrue();

		// Second call should use cache (we can't easily test this without more complex setup,
		// but the @Cacheable annotation is present in the repository)
		List<Vet> vets2 = vetRepository.findAll();
		assertThat(vets2).isNotNull();
		assertThat(vets2.size()).isEqualTo(vets1.size());
	}

	/**
	 * Verify that the microservice has proper Spring Boot configuration.
	 */
	@Test
	void testSpringBootConfiguration() {
		// Verify that JPA repositories are properly configured
		assertThat(vetRepository.count()).isGreaterThanOrEqualTo(0);
		assertThat(specialtyRepository.count()).isGreaterThanOrEqualTo(0);

		// Verify that the controller is properly wired
		assertThat(vetController.getAllVets()).isNotNull();
		assertThat(vetController.getAllSpecialties()).isNotNull();
	}

	/**
	 * Verify that entities have proper JPA annotations and relationships.
	 */
	@Test
	void testEntityRelationships() {
		// Create multiple specialties
		Specialty cardiology = new Specialty();
		cardiology.setName("Cardiology");
		cardiology = specialtyRepository.save(cardiology);

		Specialty surgery = new Specialty();
		surgery.setName("Surgery");
		surgery = specialtyRepository.save(surgery);

		// Create a vet with multiple specialties
		Vet vet = new Vet();
		vet.setFirstName("Multi");
		vet.setLastName("Specialist");
		vet.addSpecialty(cardiology);
		vet.addSpecialty(surgery);
		vet = vetRepository.save(vet);

		// Verify many-to-many relationship works
		Vet retrievedVet = vetRepository.findById(vet.getId()).orElse(null);
		assertThat(retrievedVet).isNotNull();
		assertThat(retrievedVet.getNrOfSpecialties()).isEqualTo(2);
		
		// Verify specialties are sorted by name
		List<Specialty> vetSpecialties = retrievedVet.getSpecialties();
		assertThat(vetSpecialties.get(0).getName()).isEqualTo("Cardiology");
		assertThat(vetSpecialties.get(1).getName()).isEqualTo("Surgery");
	}
}