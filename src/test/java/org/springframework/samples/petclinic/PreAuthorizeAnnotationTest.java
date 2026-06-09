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
package org.springframework.samples.petclinic;

import org.junit.jupiter.api.Test;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test to verify that all controller endpoints have appropriate @PreAuthorize annotations
 */
class PreAuthorizeAnnotationTest {

	@Test
	void shouldHavePreAuthorizeAnnotationsOnControllerMethods() throws ClassNotFoundException {
		// Test OwnerController
		Class<?> ownerController = Class.forName("org.springframework.samples.petclinic.owner.OwnerController");
		verifyControllerHasPreAuthorizeAnnotations(ownerController);

		// Test VetController
		Class<?> vetController = Class.forName("org.springframework.samples.petclinic.vet.VetController");
		verifyControllerHasPreAuthorizeAnnotations(vetController);

		// Test VisitController
		Class<?> visitController = Class.forName("org.springframework.samples.petclinic.owner.VisitController");
		verifyControllerHasPreAuthorizeAnnotations(visitController);

		// Test PetController
		Class<?> petController = Class.forName("org.springframework.samples.petclinic.owner.PetController");
		verifyControllerHasPreAuthorizeAnnotations(petController);
	}

	private void verifyControllerHasPreAuthorizeAnnotations(Class<?> controllerClass) {
		Method[] methods = controllerClass.getDeclaredMethods();

		// Find all methods with @GetMapping or @PostMapping
		List<Method> mappingMethods = Arrays.stream(methods)
			.filter(method -> method.isAnnotationPresent(GetMapping.class)
					|| method.isAnnotationPresent(PostMapping.class))
			.collect(Collectors.toList());

		// Verify that mapping methods have @PreAuthorize annotations
		for (Method method : mappingMethods) {
			boolean hasPreAuthorize = method.isAnnotationPresent(PreAuthorize.class);
			assertThat(hasPreAuthorize)
				.as("Method %s.%s should have @PreAuthorize annotation", controllerClass.getSimpleName(),
						method.getName())
				.isTrue();
		}

		// Ensure we found some mapping methods
		assertThat(mappingMethods)
			.as("Controller %s should have methods with @GetMapping or @PostMapping", controllerClass.getSimpleName())
			.isNotEmpty();
	}

}