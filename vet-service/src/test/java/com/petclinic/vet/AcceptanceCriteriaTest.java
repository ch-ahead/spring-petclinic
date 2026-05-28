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

import java.io.File;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test to verify all acceptance criteria for the Vet microservice extraction.
 */
@SpringBootTest
@ActiveProfiles("test")
class AcceptanceCriteriaTest {

	@Autowired
	private VetController vetController;

	@Autowired
	private VetRepository vetRepository;

	@Autowired
	private SpecialtyRepository specialtyRepository;

	/**
	 * Acceptance Criteria 1: Vet microservice project structure created
	 */
	@Test
	void testVetMicroserviceProjectStructureCreated() {
		// Verify project structure exists
		assertThat(new File("pom.xml")).exists();
		assertThat(new File("src/main/java/com/petclinic/vet/VetServiceApplication.java")).exists();
		assertThat(new File("src/main/java/com/petclinic/vet/controller")).exists();
		assertThat(new File("src/main/java/com/petclinic/vet/domain")).exists();
		assertThat(new File("src/main/java/com/petclinic/vet/repository")).exists();
		assertThat(new File("src/main/resources/application.properties")).exists();
		assertThat(new File("Dockerfile")).exists();
		assertThat(new File("k8s/vet-service.yml")).exists();
		
		// Verify Spring Boot application loads
		assertThat(vetController).isNotNull();
		assertThat(vetRepository).isNotNull();
		assertThat(specialtyRepository).isNotNull();
	}

	/**
	 * Acceptance Criteria 2: Vet and Specialty entities extracted with relationships
	 */
	@Test
	void testVetAndSpecialtyEntitiesExtractedWithRelationships() {
		// Create and save a specialty
		Specialty cardiology = new Specialty();
		cardiology.setName("Cardiology");
		cardiology = specialtyRepository.save(cardiology);
		assertThat(cardiology.getId()).isNotNull();

		// Create and save a vet
		Vet vet = new Vet();
		vet.setFirstName("Dr. John");
		vet.setLastName("Smith");
		vet = vetRepository.save(vet);
		assertThat(vet.getId()).isNotNull();

		// Test many-to-many relationship
		vet.addSpecialty(cardiology);
		vet = vetRepository.save(vet);

		// Verify relationship is persisted
		Vet savedVet = vetRepository.findById(vet.getId()).orElse(null);
		assertThat(savedVet).isNotNull();
		assertThat(savedVet.getNrOfSpecialties()).isEqualTo(1);
		assertThat(savedVet.getSpecialties().get(0).getName()).isEqualTo("Cardiology");
	}

	/**
	 * Acceptance Criteria 3: Dedicated vet database schema implemented
	 */
	@Test
	void testDedicatedVetDatabaseSchemaImplemented() {
		// Test that database schema supports vet operations
		long initialVetCount = vetRepository.count();
		long initialSpecialtyCount = specialtyRepository.count();

		// Create test data
		Specialty surgery = new Specialty();
		surgery.setName("Surgery");
		surgery = specialtyRepository.save(surgery);

		Vet vet = new Vet();
		vet.setFirstName("Jane");
		vet.setLastName("Doe");
		vet.addSpecialty(surgery);
		vet = vetRepository.save(vet);

		// Verify data is persisted in dedicated schema
		assertThat(vetRepository.count()).isEqualTo(initialVetCount + 1);
		assertThat(specialtyRepository.count()).isEqualTo(initialSpecialtyCount + 1);

		// Verify relationship table works
		Vet retrievedVet = vetRepository.findById(vet.getId()).orElse(null);
		assertThat(retrievedVet).isNotNull();
		assertThat(retrievedVet.getNrOfSpecialties()).isEqualTo(1);
	}

	/**
	 * Acceptance Criteria 4: Vet service deployable independently
	 */
	@Test
	void testVetServiceDeployableIndependently() {
		// Verify JAR file exists (built by Maven)
		File jarFile = new File("target/vet-service-1.0.0-SNAPSHOT.jar");
		assertThat(jarFile).exists();
		assertThat(jarFile.length()).isGreaterThan(0);

		// Verify Dockerfile exists for containerization
		File dockerfile = new File("Dockerfile");
		assertThat(dockerfile).exists();

		// Verify Kubernetes deployment configuration exists
		File k8sConfig = new File("k8s/vet-service.yml");
		assertThat(k8sConfig).exists();

		// Verify application can start (Spring context loads successfully)
		assertThat(vetController).isNotNull();
	}

	/**
	 * Acceptance Criteria 5: API for vet lookup and specialty management implemented
	 */
	@Test
	void testAPIForVetLookupAndSpecialtyManagementImplemented() {
		// Create test data
		Specialty dentistry = new Specialty();
		dentistry.setName("Dentistry");
		dentistry = specialtyRepository.save(dentistry);

		Vet vet = new Vet();
		vet.setFirstName("Alice");
		vet.setLastName("Johnson");
		vet.addSpecialty(dentistry);
		vet = vetRepository.save(vet);

		// Test vet lookup API
		List<Vet> allVets = vetController.getAllVets();
		assertThat(allVets).isNotNull();

		ResponseEntity<Vet> vetResponse = vetController.getVetById(vet.getId());
		assertThat(vetResponse.getStatusCode().is2xxSuccessful()).isTrue();
		assertThat(vetResponse.getBody()).isNotNull();
		assertThat(vetResponse.getBody().getFirstName()).isEqualTo("Alice");

		// Test specialty management API
		List<Specialty> allSpecialties = vetController.getAllSpecialties();
		assertThat(allSpecialties).isNotNull();

		ResponseEntity<Specialty> specialtyResponse = vetController.getSpecialtyById(dentistry.getId());
		assertThat(specialtyResponse.getStatusCode().is2xxSuccessful()).isTrue();
		assertThat(specialtyResponse.getBody()).isNotNull();
		assertThat(specialtyResponse.getBody().getName()).isEqualTo("Dentistry");

		// Test not found handling
		ResponseEntity<Vet> notFoundVet = vetController.getVetById(99999);
		assertThat(notFoundVet.getStatusCode().is4xxClientError()).isTrue();

		ResponseEntity<Specialty> notFoundSpecialty = vetController.getSpecialtyById(99999);
		assertThat(notFoundSpecialty.getStatusCode().is4xxClientError()).isTrue();
	}
}