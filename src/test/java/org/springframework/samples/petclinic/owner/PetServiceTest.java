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
package org.springframework.samples.petclinic.owner;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.validation.BindingResult;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Test class for {@link PetService}
 */
@ExtendWith(MockitoExtension.class)
class PetServiceTest {

	@Mock
	private OwnerRepository ownerRepository;

	@Mock
	private PetTypeRepository petTypeRepository;

	private PetService petService;

	private Owner testOwner;

	private Pet testPet;

	private PetType testPetType;

	@BeforeEach
	void setUp() {
		petService = new PetService(ownerRepository, petTypeRepository);

		testOwner = new Owner();
		testOwner.setId(1);
		testOwner.setFirstName("John");
		testOwner.setLastName("Doe");

		testPetType = new PetType();
		testPetType.setId(1);
		testPetType.setName("dog");

		testPet = new Pet();
		testPet.setId(1);
		testPet.setName("Max");
		testPet.setType(testPetType);
		testPet.setBirthDate(LocalDate.now().minusYears(2));

		// Add pet to owner's collection
		testOwner.getPets().add(testPet);
	}

	@Test
	void shouldFindOwnerById() {
		// given
		given(ownerRepository.findById(1)).willReturn(Optional.of(testOwner));

		// when
		Owner result = petService.findOwnerById(1);

		// then
		assertThat(result).isEqualTo(testOwner);
		verify(ownerRepository).findById(1);
	}

	@Test
	void shouldThrowExceptionWhenOwnerNotFound() {
		// given
		given(ownerRepository.findById(999)).willReturn(Optional.empty());

		// when & then
		assertThatThrownBy(() -> petService.findOwnerById(999)).isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("Owner not found with id: 999");
	}

	@Test
	void shouldFindAllPetTypes() {
		// given
		Collection<PetType> expectedTypes = List.of(testPetType);
		given(petTypeRepository.findPetTypes()).willReturn((List<PetType>) expectedTypes);

		// when
		Collection<PetType> result = petService.findAllPetTypes();

		// then
		assertThat(result).isEqualTo(expectedTypes);
		verify(petTypeRepository).findPetTypes();
	}

	@Test
	void shouldCreateNewPet() {
		// when
		Pet result = petService.createNewPet();

		// then
		assertThat(result).isNotNull();
		assertThat(result.isNew()).isTrue();
	}

	@Test
	void shouldFindPetByOwnerAndPetId() {
		// given
		given(ownerRepository.findById(1)).willReturn(Optional.of(testOwner));

		// when
		Pet result = petService.findPetByOwnerAndPetId(1, 1);

		// then
		assertThat(result).isEqualTo(testPet);
	}

	@Test
	void shouldReturnNewPetWhenPetIdIsNull() {
		// when
		Pet result = petService.findPetByOwnerAndPetId(1, null);

		// then
		assertThat(result).isNotNull();
		assertThat(result.isNew()).isTrue();
	}

	@Test
	void shouldValidatePetForCreation() {
		// given
		Pet newPet = new Pet();
		newPet.setName("Buddy");
		newPet.setType(testPetType);
		newPet.setBirthDate(LocalDate.now().minusMonths(6));

		BindingResult bindingResult = mock(BindingResult.class);
		when(bindingResult.hasErrors()).thenReturn(false);

		// when
		boolean isValid = petService.validatePetForCreation(testOwner, newPet, bindingResult);

		// then
		assertThat(isValid).isTrue();
	}

	@Test
	void shouldRejectDuplicatePetName() {
		// given
		Pet duplicatePet = new Pet();
		duplicatePet.setName("Max"); // Same name as existing pet
		duplicatePet.setType(testPetType);
		duplicatePet.setBirthDate(LocalDate.now().minusMonths(6));

		BindingResult bindingResult = mock(BindingResult.class);
		when(bindingResult.hasErrors()).thenReturn(true);

		// when
		boolean isValid = petService.validatePetForCreation(testOwner, duplicatePet, bindingResult);

		// then
		assertThat(isValid).isFalse();
		verify(bindingResult).rejectValue("name", "duplicate", "already exists");
	}

	@Test
	void shouldRejectFutureBirthDate() {
		// given
		Pet futurePet = new Pet();
		futurePet.setName("Future");
		futurePet.setType(testPetType);
		futurePet.setBirthDate(LocalDate.now().plusDays(1)); // Future date

		BindingResult bindingResult = mock(BindingResult.class);
		when(bindingResult.hasErrors()).thenReturn(true);

		// when
		boolean isValid = petService.validatePetForCreation(testOwner, futurePet, bindingResult);

		// then
		assertThat(isValid).isFalse();
		verify(bindingResult).rejectValue("birthDate", "typeMismatch.birthDate");
	}

	@Test
	void shouldCreatePet() {
		// given
		Pet newPet = new Pet();
		newPet.setName("Buddy");
		newPet.setType(testPetType);
		newPet.setBirthDate(LocalDate.now().minusMonths(6));

		given(ownerRepository.save(testOwner)).willReturn(testOwner);

		// when
		petService.createPet(testOwner, newPet);

		// then
		assertThat(testOwner.getPets()).contains(newPet);
		verify(ownerRepository).save(testOwner);
	}

	@Test
	void shouldValidatePetForUpdate() {
		// given
		testPet.setName("UpdatedMax");
		BindingResult bindingResult = mock(BindingResult.class);
		when(bindingResult.hasErrors()).thenReturn(false);

		// when
		boolean isValid = petService.validatePetForUpdate(testOwner, testPet, bindingResult);

		// then
		assertThat(isValid).isTrue();
	}

	@Test
	void shouldUpdatePet() {
		// given
		String newName = "UpdatedMax";
		testPet.setName(newName);
		given(ownerRepository.save(testOwner)).willReturn(testOwner);

		// when
		petService.updatePet(testOwner, testPet);

		// then
		Pet updatedPet = testOwner.getPet(testPet.getId());
		assertThat(updatedPet).isNotNull();
		assertThat(updatedPet.getName()).isEqualTo(newName);
		verify(ownerRepository).save(testOwner);
	}

}