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
package com.petclinic.pet.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

/**
 * Test class for Visit domain entity.
 *
 * @author PetClinic Team
 */
class VisitTest {

	@Test
	void testVisitCreation() {
		Visit visit = new Visit();

		assertThat(visit.getDate()).isEqualTo(LocalDate.now());
		assertThat(visit.isNew()).isTrue();
	}

	@Test
	void testVisitWithDetails() {
		Visit visit = new Visit();
		visit.setDescription("Annual checkup");
		visit.setDate(LocalDate.of(2023, 6, 15));
		visit.setVetId(1);

		assertThat(visit.getDescription()).isEqualTo("Annual checkup");
		assertThat(visit.getDate()).isEqualTo(LocalDate.of(2023, 6, 15));
		assertThat(visit.getVetId()).isEqualTo(1);
	}

}