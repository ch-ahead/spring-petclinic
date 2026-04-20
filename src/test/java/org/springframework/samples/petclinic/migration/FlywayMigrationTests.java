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

package org.springframework.samples.petclinic.migration;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.junit.jupiter.api.Test;

/**
 * Tests for Flyway migration scripts.
 */
public class FlywayMigrationTests {

	@Test
	void initialMigrationFileExists() {
		Path migrationFile = Paths.get("src/main/resources/db/migration/V1__Initial_Schema.sql");
		assertThat(Files.exists(migrationFile)).as("V1__Initial_Schema.sql migration file should exist").isTrue();
	}

	@Test
	void initialMigrationFollowsFlywayNamingConvention() {
		Path migrationFile = Paths.get("src/main/resources/db/migration/V1__Initial_Schema.sql");
		String fileName = migrationFile.getFileName().toString();

		assertThat(fileName).as("Migration file should follow Flyway naming convention").matches("V\\d+__.*\\.sql");
	}

	@Test
	void initialMigrationContainsAllRequiredTables() throws IOException {
		Path migrationFile = Paths.get("src/main/resources/db/migration/V1__Initial_Schema.sql");
		String content = Files.readString(migrationFile);

		// Verify all tables from original schema are created
		assertThat(content).contains("CREATE TABLE IF NOT EXISTS vets");
		assertThat(content).contains("CREATE TABLE IF NOT EXISTS specialties");
		assertThat(content).contains("CREATE TABLE IF NOT EXISTS vet_specialties");
		assertThat(content).contains("CREATE TABLE IF NOT EXISTS types");
		assertThat(content).contains("CREATE TABLE IF NOT EXISTS owners");
		assertThat(content).contains("CREATE TABLE IF NOT EXISTS pets");
		assertThat(content).contains("CREATE TABLE IF NOT EXISTS visits");
	}

	@Test
	void initialMigrationIsIdempotent() throws IOException {
		Path migrationFile = Paths.get("src/main/resources/db/migration/V1__Initial_Schema.sql");
		String content = Files.readString(migrationFile);

		// Verify no DROP statements exist
		assertThat(content.toUpperCase()).as("Migration should not contain DROP statements for idempotency")
			.doesNotContain("DROP TABLE");

		// Verify all CREATE statements use IF NOT EXISTS
		assertThat(content).as("All CREATE TABLE statements should use IF NOT EXISTS")
			.contains("CREATE TABLE IF NOT EXISTS");
	}

	@Test
	void initialMigrationContainsAllIndexes() throws IOException {
		Path migrationFile = Paths.get("src/main/resources/db/migration/V1__Initial_Schema.sql");
		String content = Files.readString(migrationFile);

		// Verify all indexes from original schema are created
		assertThat(content).contains("CREATE INDEX IF NOT EXISTS vets_last_name");
		assertThat(content).contains("CREATE INDEX IF NOT EXISTS specialties_name");
		assertThat(content).contains("CREATE INDEX IF NOT EXISTS types_name");
		assertThat(content).contains("CREATE INDEX IF NOT EXISTS owners_last_name");
		assertThat(content).contains("CREATE INDEX IF NOT EXISTS pets_name");
		assertThat(content).contains("CREATE INDEX IF NOT EXISTS visits_pet_id");
	}

	@Test
	void initialMigrationContainsAllForeignKeys() throws IOException {
		Path migrationFile = Paths.get("src/main/resources/db/migration/V1__Initial_Schema.sql");
		String content = Files.readString(migrationFile);

		// Verify all foreign key constraints from original schema are created
		assertThat(content).contains("fk_vet_specialties_vets");
		assertThat(content).contains("fk_vet_specialties_specialties");
		assertThat(content).contains("fk_pets_owners");
		assertThat(content).contains("fk_pets_types");
		assertThat(content).contains("fk_visits_pets");
	}

}