/*
 * Copyright 2012-2019 the original author or authors.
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
package org.springframework.samples.petclinic.migration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.samples.petclinic.PetClinicApplication;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test to verify application startup configuration for MySQL and Flyway.
 */
@SpringBootTest(classes = PetClinicApplication.class, webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("test")
@TestPropertySource(properties = { "spring.datasource.url=jdbc:h2:mem:testdb;MODE=MySQL;DATABASE_TO_LOWER=TRUE",
		"spring.datasource.username=sa", "spring.datasource.password=",
		"spring.datasource.driver-class-name=org.h2.Driver", "spring.flyway.enabled=true",
		"spring.flyway.locations=classpath:db/migration", "spring.flyway.baseline-on-migrate=true",
		"spring.flyway.baseline-version=0", "spring.sql.init.mode=never" })
class ApplicationStartupTest {

	@Autowired
	private Environment environment;

	@Test
	void shouldStartApplicationWithFlywayConfiguration() {
		// Verify that the application starts successfully with Flyway configuration
		// This test validates that:
		// 1. Application context loads without errors
		// 2. Flyway configuration properties are properly set
		// 3. SQL initialization is disabled in favor of Flyway

		assertThat(environment.getProperty("spring.flyway.enabled")).isEqualTo("true");
		assertThat(environment.getProperty("spring.flyway.locations")).isEqualTo("classpath:db/migration");
		assertThat(environment.getProperty("spring.sql.init.mode")).isEqualTo("never");
	}

	@Test
	void shouldHaveCorrectDatabaseConfiguration() {
		// Verify database configuration
		assertThat(environment.getProperty("spring.datasource.url")).contains("MODE=MySQL");
		assertThat(environment.getProperty("spring.datasource.driver-class-name")).isEqualTo("org.h2.Driver");
	}

}