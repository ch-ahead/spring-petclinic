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

import com.petclinic.pet.client.VetServiceClient;
import com.petclinic.pet.domain.Visit;
import com.petclinic.pet.repository.VisitRepository;

/**
 * Test class for VisitService.
 *
 * @author PetClinic Team
 */
@ExtendWith(MockitoExtension.class)
class VisitServiceTest {

	@Mock
	private VisitRepository visitRepository;

	@Mock
	private VetServiceClient vetServiceClient;

	private VisitService visitService;

	@BeforeEach
	void setUp() {
		visitService = new VisitService(visitRepository, vetServiceClient);
	}

	@Test
	void testSaveVisitWithValidVet() {
		// Given
		Visit visit = createTestVisit();
		when(vetServiceClient.vetExists(1)).thenReturn(true);
		when(visitRepository.save(any(Visit.class))).thenReturn(visit);

		// When
		Visit savedVisit = visitService.save(visit);

		// Then
		assertThat(savedVisit).isEqualTo(visit);
		verify(vetServiceClient).vetExists(1);
		verify(visitRepository).save(visit);
	}

	@Test
	void testSaveVisitWithInvalidVet() {
		// Given
		Visit visit = createTestVisit();
		when(vetServiceClient.vetExists(1)).thenReturn(false);

		// When & Then
		assertThatThrownBy(() -> visitService.save(visit)).isInstanceOf(IllegalArgumentException.class)
			.hasMessage("Vet with ID 1 does not exist");
	}

	@Test
	void testSaveVisitWithNullVetId() {
		// Given
		Visit visit = createTestVisit();
		visit.setVetId(null);
		when(visitRepository.save(any(Visit.class))).thenReturn(visit);

		// When
		Visit savedVisit = visitService.save(visit);

		// Then
		assertThat(savedVisit).isEqualTo(visit);
		verify(visitRepository).save(visit);
	}

	@Test
	void testFindById() {
		// Given
		Visit visit = createTestVisit();
		when(visitRepository.findById(1)).thenReturn(Optional.of(visit));

		// When
		Optional<Visit> foundVisit = visitService.findById(1);

		// Then
		assertThat(foundVisit).isPresent();
		assertThat(foundVisit.get()).isEqualTo(visit);
	}

	@Test
	void testFindByVetId() {
		// Given
		Visit visit1 = createTestVisit();
		Visit visit2 = createTestVisit();
		visit2.setDescription("Follow-up");
		List<Visit> visits = Arrays.asList(visit1, visit2);
		when(visitRepository.findByVetId(1)).thenReturn(visits);

		// When
		List<Visit> foundVisits = visitService.findByVetId(1);

		// Then
		assertThat(foundVisits).hasSize(2);
		assertThat(foundVisits).contains(visit1, visit2);
	}

	@Test
	void testFindAll() {
		// Given
		Visit visit1 = createTestVisit();
		Visit visit2 = createTestVisit();
		visit2.setDescription("Follow-up");
		List<Visit> visits = Arrays.asList(visit1, visit2);
		when(visitRepository.findAll()).thenReturn(visits);

		// When
		List<Visit> foundVisits = visitService.findAll();

		// Then
		assertThat(foundVisits).hasSize(2);
		assertThat(foundVisits).contains(visit1, visit2);
	}

	@Test
	void testDeleteById() {
		// When
		visitService.deleteById(1);

		// Then
		verify(visitRepository).deleteById(1);
	}

	private Visit createTestVisit() {
		Visit visit = new Visit();
		visit.setId(1);
		visit.setDescription("Annual checkup");
		visit.setDate(LocalDate.of(2023, 6, 15));
		visit.setVetId(1);
		return visit;
	}

}