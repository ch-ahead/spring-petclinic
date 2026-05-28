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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

/**
 * Test class for {@link OwnerService}
 */
@ExtendWith(MockitoExtension.class)
class OwnerServiceTest {

	@Mock
	private OwnerRepository ownerRepository;

	private OwnerService ownerService;

	private Owner testOwner;

	@BeforeEach
	void setUp() {
		ownerService = new OwnerService(ownerRepository);

		testOwner = new Owner();
		testOwner.setId(1);
		testOwner.setFirstName("John");
		testOwner.setLastName("Doe");
		testOwner.setAddress("123 Main St");
		testOwner.setCity("Springfield");
		testOwner.setTelephone("1234567890");
	}

	@Test
	void shouldCreateOwner() {
		// given
		Owner newOwner = new Owner();
		newOwner.setFirstName("Jane");
		newOwner.setLastName("Smith");
		newOwner.setAddress("456 Oak Ave");
		newOwner.setCity("Springfield");
		newOwner.setTelephone("0987654321");

		given(ownerRepository.save(newOwner)).willReturn(newOwner);

		// when
		Owner savedOwner = ownerService.createOwner(newOwner);

		// then
		assertThat(savedOwner).isEqualTo(newOwner);
		verify(ownerRepository).save(newOwner);
	}

	@Test
	void shouldUpdateOwner() {
		// given
		given(ownerRepository.save(testOwner)).willReturn(testOwner);

		// when
		Owner updatedOwner = ownerService.updateOwner(testOwner);

		// then
		assertThat(updatedOwner).isEqualTo(testOwner);
		verify(ownerRepository).save(testOwner);
	}

	@Test
	void shouldFindOwnerById() {
		// given
		given(ownerRepository.findById(1)).willReturn(Optional.of(testOwner));

		// when
		Owner foundOwner = ownerService.findOwnerById(1);

		// then
		assertThat(foundOwner).isEqualTo(testOwner);
		verify(ownerRepository).findById(1);
	}

	@Test
	void shouldThrowExceptionWhenOwnerNotFound() {
		// given
		given(ownerRepository.findById(999)).willReturn(Optional.empty());

		// when & then
		assertThatThrownBy(() -> ownerService.findOwnerById(999)).isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("Owner not found with id: 999");
	}

	@Test
	void shouldFindOwnersByLastName() {
		// given
		String lastName = "Doe";
		int page = 1;
		Pageable pageable = PageRequest.of(0, 5);
		Page<Owner> expectedPage = new PageImpl<>(List.of(testOwner));

		given(ownerRepository.findByLastNameStartingWith(lastName, pageable)).willReturn(expectedPage);

		// when
		Page<Owner> result = ownerService.findOwnersByLastName(lastName, page);

		// then
		assertThat(result).isEqualTo(expectedPage);
		verify(ownerRepository).findByLastNameStartingWith(lastName, pageable);
	}

	@Test
	void shouldFindAllOwnersWhenLastNameIsEmpty() {
		// given
		String lastName = "";
		int page = 1;
		Pageable pageable = PageRequest.of(0, 5);
		Page<Owner> expectedPage = new PageImpl<>(List.of(testOwner));

		given(ownerRepository.findByLastNameStartingWith("", pageable)).willReturn(expectedPage);

		// when
		Page<Owner> result = ownerService.findOwnersByLastName(lastName, page);

		// then
		assertThat(result).isEqualTo(expectedPage);
		verify(ownerRepository).findByLastNameStartingWith("", pageable);
	}

}