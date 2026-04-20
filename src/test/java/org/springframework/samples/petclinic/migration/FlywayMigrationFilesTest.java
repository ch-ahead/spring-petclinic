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
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test to verify Flyway migration files are properly structured and contain expected
 * content.
 */
class FlywayMigrationFilesTest {

	@Test
	void shouldHaveSchemaCreationMigration() throws IOException {
		Resource resource = new ClassPathResource("db/migration/V1__Create_schema.sql");
		assertThat(resource.exists()).as("V1__Create_schema.sql should exist").isTrue();

		String content = Files.readString(Paths.get(resource.getURI()));

		// Verify all required tables are created
		assertThat(content).contains("CREATE TABLE IF NOT EXISTS vets");
		assertThat(content).contains("CREATE TABLE IF NOT EXISTS specialties");
		assertThat(content).contains("CREATE TABLE IF NOT EXISTS vet_specialties");
		assertThat(content).contains("CREATE TABLE IF NOT EXISTS types");
		assertThat(content).contains("CREATE TABLE IF NOT EXISTS owners");
		assertThat(content).contains("CREATE TABLE IF NOT EXISTS pets");
		assertThat(content).contains("CREATE TABLE IF NOT EXISTS visits");

		// Verify foreign key constraints
		assertThat(content).contains("FOREIGN KEY (vet_id) REFERENCES vets(id)");
		assertThat(content).contains("FOREIGN KEY (specialty_id) REFERENCES specialties(id)");
		assertThat(content).contains("FOREIGN KEY (owner_id) REFERENCES owners(id)");
		assertThat(content).contains("FOREIGN KEY (type_id) REFERENCES types(id)");
		assertThat(content).contains("FOREIGN KEY (pet_id) REFERENCES pets(id)");
	}

	@Test
	void shouldHaveDataInsertionMigration() throws IOException {
		Resource resource = new ClassPathResource("db/migration/V2__Insert_initial_data.sql");
		assertThat(resource.exists()).as("V2__Insert_initial_data.sql should exist").isTrue();

		String content = Files.readString(Paths.get(resource.getURI()));

		// Verify data insertion for all tables
		assertThat(content).contains("INSERT IGNORE INTO vets");
		assertThat(content).contains("INSERT IGNORE INTO specialties");
		assertThat(content).contains("INSERT IGNORE INTO vet_specialties");
		assertThat(content).contains("INSERT IGNORE INTO types");
		assertThat(content).contains("INSERT IGNORE INTO owners");
		assertThat(content).contains("INSERT IGNORE INTO pets");
		assertThat(content).contains("INSERT IGNORE INTO visits");

		// Verify specific sample data
		assertThat(content).contains("'James', 'Carter'");
		assertThat(content).contains("'radiology'");
		assertThat(content).contains("'cat'");
		assertThat(content).contains("'George', 'Franklin'");
	}

	@Test
	void shouldUseMySQLSpecificSyntax() throws IOException {
		Resource schemaResource = new ClassPathResource("db/migration/V1__Create_schema.sql");
		String schemaContent = Files.readString(Paths.get(schemaResource.getURI()));

		// Verify MySQL-specific syntax
		assertThat(schemaContent).contains("engine=InnoDB");
		assertThat(schemaContent).contains("AUTO_INCREMENT");
		assertThat(schemaContent).contains("INT(4) UNSIGNED");

		Resource dataResource = new ClassPathResource("db/migration/V2__Insert_initial_data.sql");
		String dataContent = Files.readString(Paths.get(dataResource.getURI()));

		// Verify MySQL-specific INSERT IGNORE syntax
		assertThat(dataContent).contains("INSERT IGNORE INTO");
	}

	@Test
	void shouldHaveProperMigrationVersioning() throws IOException {
		// Verify migration files follow proper naming convention
		Resource v1 = new ClassPathResource("db/migration/V1__Create_schema.sql");
		Resource v2 = new ClassPathResource("db/migration/V2__Insert_initial_data.sql");

		assertThat(v1.exists()).as("V1 migration should exist").isTrue();
		assertThat(v2.exists()).as("V2 migration should exist").isTrue();

		// Verify file names follow Flyway convention
		assertThat(v1.getFilename()).matches("V\\d+__.*\\.sql");
		assertThat(v2.getFilename()).matches("V\\d+__.*\\.sql");
	}

}