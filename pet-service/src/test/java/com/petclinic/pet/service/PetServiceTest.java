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
package com.petclinic.pet.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.petclinic.pet.client.OwnerServiceClient;
import com.petclinic.pet.domain.Pet;
import com.petclinic.pet.domain.PetType;
import com.petclinic.pet.repository.PetRepository;

/**
 * Test class for PetService.
 *
 * @author PetClinic Team
 */
@ExtendWith(MockitoExtension.class)
class PetServiceTest {

	@Mock
	private PetRepository petRepository;

	@Mock
	private OwnerServiceClient ownerServiceClient;

	private PetService petService;

	@BeforeEach
	void setUp() {
		petService = new PetService(petRepository, ownerServiceClient);
	}

	@Test
	void testSavePetWithValidOwner() {
		// Given
		Pet pet = createTestPet();
		when(ownerServiceClient.ownerExists(1)).thenReturn(true);
		when(petRepository.save(any(Pet.class))).thenReturn(pet);

		// When
		Pet savedPet = petService.save(pet);

		// Then
		assertThat(savedPet).isEqualTo(pet);
		verify(ownerServiceClient).ownerExists(1);
		verify(petRepository).save(pet);
	}

	@Test
	void testSavePetWithInvalidOwner() {
		// Given
		Pet pet = createTestPet();
		when(ownerServiceClient.ownerExists(1)).thenReturn(false);

		// When & Then
		assertThatThrownBy(() -> petService.save(pet)).isInstanceOf(IllegalArgumentException.class)
			.hasMessage("Owner with ID 1 does not exist");
	}

	@Test
	void testSavePetWithNullOwnerId() {
		// Given
		Pet pet = createTestPet();
		pet.setOwnerId(null);
		when(petRepository.save(any(Pet.class))).thenReturn(pet);

		// When
		Pet savedPet = petService.save(pet);

		// Then
		assertThat(savedPet).isEqualTo(pet);
		verify(petRepository).save(pet);
	}

	@Test
	void testFindById() {
		// Given
		Pet pet = createTestPet();
		when(petRepository.findById(1)).thenReturn(Optional.of(pet));

		// When
		Optional<Pet> foundPet = petService.findById(1);

		// Then
		assertThat(foundPet).isPresent();
		assertThat(foundPet.get()).isEqualTo(pet);
	}

	@Test
	void testFindByOwnerId() {
		// Given
		Pet pet1 = createTestPet();
		Pet pet2 = createTestPet();
		pet2.setName("Buddy");
		List<Pet> pets = Arrays.asList(pet1, pet2);
		when(petRepository.findByOwnerId(1)).thenReturn(pets);

		// When
		List<Pet> foundPets = petService.findByOwnerId(1);

		// Then
		assertThat(foundPets).hasSize(2);
		assertThat(foundPets).contains(pet1, pet2);
	}

	@Test
	void testFindAll() {
		// Given
		Pet pet1 = createTestPet();
		Pet pet2 = createTestPet();
		pet2.setName("Buddy");
		List<Pet> pets = Arrays.asList(pet1, pet2);
		when(petRepository.findAll()).thenReturn(pets);

		// When
		List<Pet> foundPets = petService.findAll();

		// Then
		assertThat(foundPets).hasSize(2);
		assertThat(foundPets).contains(pet1, pet2);
	}

	@Test
	void testDeleteById() {
		// When
		petService.deleteById(1);

		// Then
		verify(petRepository).deleteById(1);
	}

	private Pet createTestPet() {
		Pet pet = new Pet();
		pet.setId(1);
		pet.setName("Fluffy");
		pet.setBirthDate(LocalDate.of(2020, 1, 1));
		pet.setOwnerId(1);

		PetType petType = new PetType();
		petType.setId(1);
		petType.setName("Dog");
		pet.setType(petType);

		return pet;
	}

}