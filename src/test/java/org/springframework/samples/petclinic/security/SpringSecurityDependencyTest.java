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

package org.springframework.samples.petclinic.security;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test to verify Spring Security dependencies are properly added to pom.xml
 */
class SpringSecurityDependencyTest {

	@Test
	void shouldHaveSpringSecurityDependenciesInPom() throws IOException {
		String pomContent = Files.readString(Paths.get("pom.xml"));

		// Verify Spring Security starter dependency
		assertThat(pomContent).contains("spring-boot-starter-security");

		// Verify Thymeleaf Spring Security extras dependency
		assertThat(pomContent).contains("thymeleaf-extras-springsecurity6");

		// Verify Spring Security test dependency
		assertThat(pomContent).contains("spring-security-test");
	}

}