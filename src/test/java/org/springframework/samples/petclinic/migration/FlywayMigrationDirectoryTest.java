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
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for Flyway migration directory structure.
 *
 * @author Spring PetClinic Team
 */
class FlywayMigrationDirectoryTest {

	@Test
	void flywayMigrationDirectoryExists() throws IOException {
		// Test that the standard Flyway migration directory exists
		ClassPathResource migrationDir = new ClassPathResource("db/migration");
		assertThat(migrationDir.exists()).as("Flyway migration directory should exist at db/migration").isTrue();
	}

	@Test
	void flywayMigrationDirectoryIsDirectory() throws IOException {
		// Test that db/migration is actually a directory
		ClassPathResource migrationDir = new ClassPathResource("db/migration");
		assertThat(migrationDir.getFile().isDirectory()).as("db/migration should be a directory").isTrue();
	}

	@Test
	void flywayMigrationDirectoryFollowsStandardLocation() {
		// Test that the directory follows Spring Boot Flyway auto-configuration
		// conventions
		// Spring Boot expects migrations at classpath:db/migration by default
		ClassPathResource migrationDir = new ClassPathResource("db/migration");
		assertThat(migrationDir.exists())
			.as("Migration directory should be at the standard Spring Boot Flyway location")
			.isTrue();
	}

}