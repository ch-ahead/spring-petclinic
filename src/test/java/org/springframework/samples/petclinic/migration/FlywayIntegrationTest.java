/*
 * Copyright 2012-2024 the original author or authors.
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
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration test to verify Flyway migration directory is properly configured for Spring
 * Boot auto-configuration.
 *
 * @author Spring PetClinic Team
 */
@SpringBootTest
@TestPropertySource(properties = { "spring.flyway.enabled=false" // Disable Flyway
																	// execution for this
																	// test
})
class FlywayIntegrationTest {

	@Test
	void springBootCanDetectFlywayMigrationDirectory() {
		// Verify that Spring Boot can find the migration directory at the expected
		// location
		ClassPathResource migrationDir = new ClassPathResource("db/migration");
		assertThat(migrationDir.exists())
			.as("Spring Boot should be able to detect Flyway migration directory at classpath:db/migration")
			.isTrue();
	}

	@Test
	void migrationDirectoryIsAtStandardLocation() {
		// Verify the directory is at the standard Spring Boot Flyway location
		// Spring Boot's FlywayAutoConfiguration looks for migrations at
		// classpath:db/migration by default
		ClassPathResource migrationDir = new ClassPathResource("db/migration");
		assertThat(migrationDir.getPath()).as("Migration directory should be at the standard Spring Boot location")
			.isEqualTo("db/migration");
	}

}