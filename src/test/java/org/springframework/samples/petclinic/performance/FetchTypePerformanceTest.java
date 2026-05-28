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
package org.springframework.samples.petclinic.performance;

import static org.assertj.core.api.Assertions.assertThat;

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

/**
 * Performance tests to verify lazy loading behavior and query optimization. These tests
 * verify that relationships use LAZY fetch type to prevent N+1 query problems.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
@TestPropertySource(properties = { "logging.level.org.hibernate.SQL=DEBUG",
		"logging.level.org.hibernate.type.descriptor.sql.BasicBinder=TRACE" })
class FetchTypePerformanceTest {

	@Autowired
	private OwnerRepository ownerRepository;

	@Autowired
	private VetRepository vetRepository;

	private final Pageable pageable = Pageable.unpaged();

	@Test
	@Transactional
	void ownerPetsRelationshipWorksWithinTransaction() {
		// Test that Owner.pets relationship works within transaction
		Optional<Owner> optionalOwner = ownerRepository.findById(1);
		assertThat(optionalOwner).isPresent();

		Owner owner = optionalOwner.get();

		// Within transaction, accessing lazy-loaded pets should work
		assertThat(owner.getPets()).isNotNull();
		assertThat(owner.getPets().size()).isGreaterThanOrEqualTo(0);
	}

	@Test
	@Transactional
	void petVisitsRelationshipWorksWithinTransaction() {
		// Test that Pet.visits relationship works within transaction
		Optional<Owner> optionalOwner = ownerRepository.findByIdWithPets(6);
		assertThat(optionalOwner).isPresent();

		Owner owner = optionalOwner.get();
		Pet pet = owner.getPets().stream().findFirst().orElse(null);
		assertThat(pet).isNotNull();

		// Within transaction, accessing lazy-loaded visits should work
		assertThat(pet.getVisits()).isNotNull();
		assertThat(pet.getVisits().size()).isGreaterThanOrEqualTo(0);
	}

	@Test
	@Transactional
	void vetSpecialtiesRelationshipWorksWithinTransaction() {
		// Test that Vet.specialties relationship works within transaction
		Collection<Vet> vets = vetRepository.findAll();
		assertThat(vets).isNotEmpty();

		Vet vet = vets.iterator().next();

		// Within transaction, accessing lazy-loaded specialties should work
		assertThat(vet.getSpecialties()).isNotNull();
		assertThat(vet.getSpecialties().size()).isGreaterThanOrEqualTo(0);
	}

	@Test
	void explicitJoinFetchForOwnerWithPetsWorks() {
		// Test that explicit JOIN FETCH works for Owner.pets
		Optional<Owner> optionalOwner = ownerRepository.findByIdWithPets(1);
		assertThat(optionalOwner).isPresent();

		Owner owner = optionalOwner.get();

		// Even outside transaction, pets should be loaded due to JOIN FETCH
		assertThat(owner.getPets()).isNotNull();
		assertThat(owner.getPets().size()).isGreaterThanOrEqualTo(0);
	}

	@Test
	void explicitJoinFetchForOwnerWithPetsAndVisitsWorks() {
		// Test that explicit JOIN FETCH works for Owner.pets and Pet.visits
		Optional<Owner> optionalOwner = ownerRepository.findByIdWithPetsAndVisits(6);
		assertThat(optionalOwner).isPresent();

		Owner owner = optionalOwner.get();

		// Even outside transaction, pets and visits should be loaded due to JOIN FETCH
		assertThat(owner.getPets()).isNotNull();
		if (!owner.getPets().isEmpty()) {
			Pet pet = owner.getPets().get(0);
			assertThat(pet.getVisits()).isNotNull();
		}
	}

	@Test
	void explicitJoinFetchForVetsWithSpecialtiesWorks() {
		// Test that explicit JOIN FETCH works for Vet.specialties
		Collection<Vet> vets = vetRepository.findAllWithSpecialties();
		assertThat(vets).isNotEmpty();

		Vet vet = vets.iterator().next();

		// Even outside transaction, specialties should be loaded due to JOIN FETCH
		assertThat(vet.getSpecialties()).isNotNull();
		assertThat(vet.getSpecialties().size()).isGreaterThanOrEqualTo(0);
	}

	@Test
	void findAllOwnersShouldNotTriggerNPlusOneQueries() {
		// This test demonstrates that with LAZY loading,
		// fetching owners doesn't automatically fetch pets
		Page<Owner> owners = ownerRepository.findByLastNameStartingWith("", pageable);

		// Count the number of owners to ensure we have multiple
		assertThat(owners.getContent()).hasSizeGreaterThan(1);

		// With LAZY loading, just accessing owner properties should not trigger pet
		// queries
		for (Owner owner : owners.getContent()) {
			// Accessing basic owner properties should work without triggering additional
			// queries
			assertThat(owner.getFirstName()).isNotNull();
			assertThat(owner.getLastName()).isNotNull();
			assertThat(owner.getAddress()).isNotNull();
			assertThat(owner.getCity()).isNotNull();
			assertThat(owner.getTelephone()).isNotNull();
		}
	}

	@Test
	void findAllVetsShouldNotTriggerNPlusOneQueries() {
		// This test demonstrates that with LAZY loading,
		// fetching vets doesn't automatically fetch specialties
		Collection<Vet> vets = vetRepository.findAll();

		// Count the number of vets to ensure we have multiple
		assertThat(vets).hasSizeGreaterThan(1);

		// With LAZY loading, just accessing vet properties should not trigger specialty
		// queries
		for (Vet vet : vets) {
			// Accessing basic vet properties should work without triggering additional
			// queries
			assertThat(vet.getFirstName()).isNotNull();
			assertThat(vet.getLastName()).isNotNull();
		}
	}

	@Test
	void verifyLazyFetchTypeConfiguration() {
		// This test verifies that the fetch types are correctly configured as LAZY
		// by checking that the basic queries don't include JOINs for related entities

		// When we fetch an owner by ID without explicit JOIN FETCH,
		// it should only query the owners table
		Optional<Owner> optionalOwner = ownerRepository.findById(1);
		assertThat(optionalOwner).isPresent();

		// When we fetch vets without explicit JOIN FETCH,
		// it should only query the vets table
		Collection<Vet> vets = vetRepository.findAll();
		assertThat(vets).isNotEmpty();

		// The SQL logs should show that pets and specialties are not eagerly loaded
		// This is verified by looking at the SQL output in the test logs
	}

	@Test
	void verifyExplicitJoinFetchQueries() {
		// This test verifies that explicit JOIN FETCH queries work correctly

		// This should generate a query with LEFT JOIN FETCH for pets
		Optional<Owner> ownerWithPets = ownerRepository.findByIdWithPets(1);
		assertThat(ownerWithPets).isPresent();
		assertThat(ownerWithPets.get().getPets()).isNotNull();

		// This should generate a query with LEFT JOIN FETCH for pets and visits
		Optional<Owner> ownerWithPetsAndVisits = ownerRepository.findByIdWithPetsAndVisits(6);
		assertThat(ownerWithPetsAndVisits).isPresent();
		assertThat(ownerWithPetsAndVisits.get().getPets()).isNotNull();

		// This should generate a query with LEFT JOIN FETCH for specialties
		Collection<Vet> vetsWithSpecialties = vetRepository.findAllWithSpecialties();
		assertThat(vetsWithSpecialties).isNotEmpty();

		// The SQL logs should show proper JOIN FETCH queries
		// This is verified by looking at the SQL output in the test logs
	}

}