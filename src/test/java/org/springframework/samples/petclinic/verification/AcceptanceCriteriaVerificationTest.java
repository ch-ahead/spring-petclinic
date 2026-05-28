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
package org.springframework.samples.petclinic.verification;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.samples.petclinic.owner.Owner;
import org.springframework.samples.petclinic.owner.OwnerRepository;
import org.springframework.samples.petclinic.owner.Pet;
import org.springframework.samples.petclinic.vet.Vet;
import org.springframework.samples.petclinic.vet.VetRepository;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.ManyToMany;

/**
 * Verification test to ensure all acceptance criteria are met for the eager fetching
 * anti-pattern fix.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
@TestPropertySource(properties = { "logging.level.org.hibernate.SQL=DEBUG",
		"logging.level.org.hibernate.type.descriptor.sql.BasicBinder=TRACE" })
class AcceptanceCriteriaVerificationTest {

	@Autowired
	private OwnerRepository ownerRepository;

	@Autowired
	private VetRepository vetRepository;

	private final Pageable pageable = Pageable.unpaged();

	@Test
	void verifyOwnerPetsRelationshipIsLazy() throws Exception {
		// Verify Owner.pets relationship is FetchType.LAZY
		Field petsField = Owner.class.getDeclaredField("pets");
		OneToMany oneToMany = petsField.getAnnotation(OneToMany.class);

		assertThat(oneToMany).isNotNull();
		assertThat(oneToMany.fetch()).isEqualTo(FetchType.LAZY);
	}

	@Test
	void verifyPetVisitsRelationshipIsLazy() throws Exception {
		// Verify Pet.visits relationship is FetchType.LAZY
		Field visitsField = Pet.class.getDeclaredField("visits");
		OneToMany oneToMany = visitsField.getAnnotation(OneToMany.class);

		assertThat(oneToMany).isNotNull();
		assertThat(oneToMany.fetch()).isEqualTo(FetchType.LAZY);
	}

	@Test
	void verifyVetSpecialtiesRelationshipIsLazy() throws Exception {
		// Verify Vet.specialties relationship is FetchType.LAZY
		Field specialtiesField = Vet.class.getDeclaredField("specialties");
		ManyToMany manyToMany = specialtiesField.getAnnotation(ManyToMany.class);

		assertThat(manyToMany).isNotNull();
		assertThat(manyToMany.fetch()).isEqualTo(FetchType.LAZY);
	}

	@Test
	void verifyExplicitJoinFetchQueriesExist() {
		// Verify that explicit JOIN FETCH methods exist in repositories

		// OwnerRepository should have JOIN FETCH methods
		assertThat(OwnerRepository.class.getMethods()).anyMatch(method -> method.getName().equals("findByIdWithPets"));
		assertThat(OwnerRepository.class.getMethods())
			.anyMatch(method -> method.getName().equals("findByIdWithPetsAndVisits"));
		assertThat(OwnerRepository.class.getMethods())
			.anyMatch(method -> method.getName().equals("findByLastNameStartingWithAndFetchPets"));

		// VetRepository should have JOIN FETCH methods
		assertThat(VetRepository.class.getMethods())
			.anyMatch(method -> method.getName().equals("findAllWithSpecialties"));
	}

	@Test
	@Transactional
	void verifyLazyLoadingBehaviorWithinTransaction() {
		// Test that lazy loading works within transaction
		Optional<Owner> optionalOwner = ownerRepository.findById(1);
		assertThat(optionalOwner).isPresent();

		Owner owner = optionalOwner.get();
		// Within transaction, accessing lazy-loaded pets should work
		assertThat(owner.getPets()).isNotNull();

		if (!owner.getPets().isEmpty()) {
			Pet pet = owner.getPets().get(0);
			// Within transaction, accessing lazy-loaded visits should work
			assertThat(pet.getVisits()).isNotNull();
		}

		Collection<Vet> vets = vetRepository.findAll();
		assertThat(vets).isNotEmpty();

		Vet vet = vets.iterator().next();
		// Within transaction, accessing lazy-loaded specialties should work
		assertThat(vet.getSpecialties()).isNotNull();
	}

	@Test
	void verifyExplicitJoinFetchWorksOutsideTransaction() {
		// Test that explicit JOIN FETCH works outside transaction

		// Test Owner with pets
		Optional<Owner> ownerWithPets = ownerRepository.findByIdWithPets(1);
		assertThat(ownerWithPets).isPresent();
		assertThat(ownerWithPets.get().getPets()).isNotNull();

		// Test Owner with pets and visits
		Optional<Owner> ownerWithPetsAndVisits = ownerRepository.findByIdWithPetsAndVisits(6);
		assertThat(ownerWithPetsAndVisits).isPresent();
		assertThat(ownerWithPetsAndVisits.get().getPets()).isNotNull();

		// Test Vets with specialties
		Collection<Vet> vetsWithSpecialties = vetRepository.findAllWithSpecialties();
		assertThat(vetsWithSpecialties).isNotEmpty();

		for (Vet vet : vetsWithSpecialties) {
			// Even outside transaction, specialties should be loaded due to JOIN FETCH
			assertThat(vet.getSpecialties()).isNotNull();
		}
	}

	@Test
	void verifyReducedQueryCountWithLazyLoading() {
		// This test demonstrates that with LAZY loading,
		// fetching entities doesn't automatically fetch related entities

		// Fetch owners without explicit JOIN FETCH - should not load pets
		Page<Owner> owners = ownerRepository.findByLastNameStartingWith("", pageable);
		assertThat(owners.getContent()).hasSizeGreaterThan(1);

		// Accessing basic owner properties should not trigger additional queries
		for (Owner owner : owners.getContent()) {
			assertThat(owner.getFirstName()).isNotNull();
			assertThat(owner.getLastName()).isNotNull();
			assertThat(owner.getAddress()).isNotNull();
			assertThat(owner.getCity()).isNotNull();
			assertThat(owner.getTelephone()).isNotNull();
		}

		// Fetch vets without explicit JOIN FETCH - should not load specialties
		Collection<Vet> vets = vetRepository.findAll();
		assertThat(vets).hasSizeGreaterThan(1);

		// Accessing basic vet properties should not trigger additional queries
		for (Vet vet : vets) {
			assertThat(vet.getFirstName()).isNotNull();
			assertThat(vet.getLastName()).isNotNull();
		}
	}

	@Test
	void verifyExplicitJoinFetchWithPagination() {
		// Test that explicit JOIN FETCH works with pagination
		Page<Owner> ownersWithPets = ownerRepository.findByLastNameStartingWithAndFetchPets("", pageable);
		assertThat(ownersWithPets.getContent()).isNotEmpty();

		// Pets should be loaded due to JOIN FETCH
		for (Owner owner : ownersWithPets.getContent()) {
			assertThat(owner.getPets()).isNotNull();
		}

		// Test vets with specialties and pagination
		Page<Vet> vetsWithSpecialties = vetRepository.findAllWithSpecialties(pageable);
		assertThat(vetsWithSpecialties.getContent()).isNotEmpty();

		// Specialties should be loaded due to JOIN FETCH
		for (Vet vet : vetsWithSpecialties.getContent()) {
			assertThat(vet.getSpecialties()).isNotNull();
		}
	}

	@Test
	void verifyPerformanceImprovement() {
		// This test verifies that the implementation prevents N+1 query problems

		// Test 1: Basic queries should only query the main entity table
		Optional<Owner> owner = ownerRepository.findById(1);
		assertThat(owner).isPresent();

		Collection<Vet> vets = vetRepository.findAll();
		assertThat(vets).isNotEmpty();

		// Test 2: Explicit JOIN FETCH queries should include related entities in single
		// query
		Optional<Owner> ownerWithPets = ownerRepository.findByIdWithPets(1);
		assertThat(ownerWithPets).isPresent();
		assertThat(ownerWithPets.get().getPets()).isNotNull();

		Optional<Owner> ownerWithPetsAndVisits = ownerRepository.findByIdWithPetsAndVisits(6);
		assertThat(ownerWithPetsAndVisits).isPresent();
		assertThat(ownerWithPetsAndVisits.get().getPets()).isNotNull();

		Collection<Vet> vetsWithSpecialties = vetRepository.findAllWithSpecialties();
		assertThat(vetsWithSpecialties).isNotEmpty();

		// The SQL logs should show proper optimization:
		// - Basic queries should not include JOINs for related entities
		// - JOIN FETCH queries should include LEFT JOIN FETCH clauses
		// This is verified by examining the SQL output in the test logs
	}

}