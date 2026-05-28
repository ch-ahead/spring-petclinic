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
package org.springframework.samples.petclinic.vet;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Collection;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

/**
 * Test class for {@link VetService}
 */
@ExtendWith(MockitoExtension.class)
class VetServiceTest {

	@Mock
	private VetRepository vetRepository;

	private VetService vetService;

	private Vet testVet;

	@BeforeEach
	void setUp() {
		vetService = new VetService(vetRepository);

		testVet = new Vet();
		testVet.setId(1);
		testVet.setFirstName("James");
		testVet.setLastName("Carter");
	}

	@Test
	void shouldFindAllVets() {
		// given
		Collection<Vet> expectedVets = List.of(testVet);
		given(vetRepository.findAll()).willReturn(expectedVets);

		// when
		Collection<Vet> result = vetService.findAllVets();

		// then
		assertThat(result).isEqualTo(expectedVets);
		verify(vetRepository).findAll();
	}

	@Test
	void shouldFindVetsPaginated() {
		// given
		int page = 1;
		Pageable pageable = PageRequest.of(0, 5);
		Page<Vet> expectedPage = new PageImpl<>(List.of(testVet));

		given(vetRepository.findAll(pageable)).willReturn(expectedPage);

		// when
		Page<Vet> result = vetService.findVetsPaginated(page);

		// then
		assertThat(result).isEqualTo(expectedPage);
		verify(vetRepository).findAll(pageable);
	}

	@Test
	void shouldCreateVetsWrapper() {
		// given
		Collection<Vet> vets = List.of(testVet);

		// when
		Vets result = vetService.createVetsWrapper(vets);

		// then
		assertThat(result.getVetList()).containsExactly(testVet);
	}

}