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
package org.springframework.samples.petclinic.service;

import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.samples.petclinic.owner.OwnerService;
import org.springframework.samples.petclinic.owner.PetService;
import org.springframework.samples.petclinic.vet.VetService;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration test to verify service layer implementation and transaction boundaries
 */
@SpringBootTest
@ActiveProfiles("test")
class ServiceLayerIntegrationTest {

	@Autowired
	private OwnerService ownerService;

	@Autowired
	private VetService vetService;

	@Autowired
	private PetService petService;

	@Test
	void shouldHaveOwnerServiceBean() {
		assertThat(ownerService).isNotNull();
		Class<?> targetClass = AopUtils.getTargetClass(ownerService);
		assertThat(targetClass.isAnnotationPresent(org.springframework.stereotype.Service.class)).isTrue();
		assertThat(targetClass.isAnnotationPresent(Transactional.class)).isTrue();
	}

	@Test
	void shouldHaveVetServiceBean() {
		assertThat(vetService).isNotNull();
		Class<?> targetClass = AopUtils.getTargetClass(vetService);
		assertThat(targetClass.isAnnotationPresent(org.springframework.stereotype.Service.class)).isTrue();
		assertThat(targetClass.isAnnotationPresent(Transactional.class)).isTrue();
	}

	@Test
	void shouldHavePetServiceBean() {
		assertThat(petService).isNotNull();
		Class<?> targetClass = AopUtils.getTargetClass(petService);
		assertThat(targetClass.isAnnotationPresent(org.springframework.stereotype.Service.class)).isTrue();
		assertThat(targetClass.isAnnotationPresent(Transactional.class)).isTrue();
	}

	@Test
	void shouldVerifyOwnerServiceTransactionBoundaries() throws NoSuchMethodException {
		Class<?> targetClass = AopUtils.getTargetClass(ownerService);
		// Verify that read-only methods are marked as such
		assertThat(targetClass.getMethod("findOwnerById", Integer.class).isAnnotationPresent(Transactional.class))
			.isTrue();
		assertThat(targetClass.getMethod("findOwnersByLastName", String.class, int.class)
			.isAnnotationPresent(Transactional.class)).isTrue();

		// Verify read-only annotation on specific methods
		Transactional findByIdAnnotation = targetClass.getMethod("findOwnerById", Integer.class)
			.getAnnotation(Transactional.class);
		assertThat(findByIdAnnotation.readOnly()).isTrue();

		Transactional findByLastNameAnnotation = targetClass.getMethod("findOwnersByLastName", String.class, int.class)
			.getAnnotation(Transactional.class);
		assertThat(findByLastNameAnnotation.readOnly()).isTrue();
	}

	@Test
	void shouldVerifyVetServiceTransactionBoundaries() throws NoSuchMethodException {
		Class<?> targetClass = AopUtils.getTargetClass(vetService);
		// Verify class-level read-only transaction
		Transactional classAnnotation = targetClass.getAnnotation(Transactional.class);
		assertThat(classAnnotation.readOnly()).isTrue();
	}

	@Test
	void shouldVerifyPetServiceTransactionBoundaries() throws NoSuchMethodException {
		Class<?> targetClass = AopUtils.getTargetClass(petService);
		// Verify that read-only methods are marked as such
		assertThat(targetClass.getMethod("findOwnerById", Integer.class).isAnnotationPresent(Transactional.class))
			.isTrue();
		assertThat(targetClass.getMethod("findAllPetTypes").isAnnotationPresent(Transactional.class)).isTrue();
		assertThat(targetClass.getMethod("findPetByOwnerAndPetId", Integer.class, Integer.class)
			.isAnnotationPresent(Transactional.class)).isTrue();

		// Verify read-only annotation on specific methods
		Transactional findOwnerAnnotation = targetClass.getMethod("findOwnerById", Integer.class)
			.getAnnotation(Transactional.class);
		assertThat(findOwnerAnnotation.readOnly()).isTrue();

		Transactional findTypesAnnotation = targetClass.getMethod("findAllPetTypes").getAnnotation(Transactional.class);
		assertThat(findTypesAnnotation.readOnly()).isTrue();

		Transactional findPetAnnotation = targetClass.getMethod("findPetByOwnerAndPetId", Integer.class, Integer.class)
			.getAnnotation(Transactional.class);
		assertThat(findPetAnnotation.readOnly()).isTrue();
	}

}