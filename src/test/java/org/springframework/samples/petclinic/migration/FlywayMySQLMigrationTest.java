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

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.flywaydb.core.api.MigrationInfoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration test to verify Flyway migrations work correctly with MySQL database.
 */
@SpringBootTest
@Testcontainers
@ActiveProfiles("mysql")
class FlywayMySQLMigrationTest {

	@Container
	@ServiceConnection
	static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0").withDatabaseName("petclinic")
		.withUsername("petclinic")
		.withPassword("petclinic");

	@Autowired
	private Flyway flyway;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Test
	void shouldExecuteFlywayMigrationsSuccessfully() {
		// Verify Flyway is configured and migrations are applied
		MigrationInfoService migrationInfoService = flyway.info();
		MigrationInfo[] migrations = migrationInfoService.all();

		assertThat(migrations).isNotEmpty();
		assertThat(migrationInfoService.current()).isNotNull();

		// Verify all migrations are applied successfully
		for (MigrationInfo migration : migrations) {
			if (migration.getVersion() != null) {
				assertThat(migration.getState().isApplied())
					.as("Migration %s should be applied", migration.getVersion())
					.isTrue();
			}
		}
	}

	@Test
	void shouldCreateAllRequiredTables() {
		// Verify all expected tables exist
		String[] expectedTables = { "vets", "specialties", "vet_specialties", "types", "owners", "pets", "visits" };

		for (String table : expectedTables) {
			Integer count = jdbcTemplate.queryForObject(
					"SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = 'petclinic' AND table_name = ?",
					Integer.class, table);
			assertThat(count).as("Table %s should exist", table).isEqualTo(1);
		}
	}

	@Test
	void shouldHaveFlywaySchemaHistoryTable() {
		// Verify Flyway schema history table exists
		Integer count = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = 'petclinic' AND table_name = 'flyway_schema_history'",
				Integer.class);
		assertThat(count).as("flyway_schema_history table should exist").isEqualTo(1);

		// Verify migration history is tracked
		Integer migrationCount = jdbcTemplate
			.queryForObject("SELECT COUNT(*) FROM flyway_schema_history WHERE success = 1", Integer.class);
		assertThat(migrationCount).as("Should have successful migrations recorded").isGreaterThan(0);
	}

	@Test
	void shouldHaveInitialDataLoaded() {
		// Verify sample data is loaded
		Integer vetCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM vets", Integer.class);
		assertThat(vetCount).as("Should have vets data").isGreaterThan(0);

		Integer ownerCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM owners", Integer.class);
		assertThat(ownerCount).as("Should have owners data").isGreaterThan(0);

		Integer petCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM pets", Integer.class);
		assertThat(petCount).as("Should have pets data").isGreaterThan(0);

		Integer typeCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM types", Integer.class);
		assertThat(typeCount).as("Should have pet types data").isGreaterThan(0);
	}

	@Test
	void shouldMaintainDataIntegrityConstraints() {
		// Test foreign key constraints work
		Integer petWithOwner = jdbcTemplate
			.queryForObject("SELECT COUNT(*) FROM pets p JOIN owners o ON p.owner_id = o.id", Integer.class);
		assertThat(petWithOwner).as("Pets should be linked to owners").isGreaterThan(0);

		Integer petWithType = jdbcTemplate
			.queryForObject("SELECT COUNT(*) FROM pets p JOIN types t ON p.type_id = t.id", Integer.class);
		assertThat(petWithType).as("Pets should be linked to types").isGreaterThan(0);

		Integer vetWithSpecialty = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM vet_specialties vs JOIN vets v ON vs.vet_id = v.id JOIN specialties s ON vs.specialty_id = s.id",
				Integer.class);
		assertThat(vetWithSpecialty).as("Vet specialties should be properly linked").isGreaterThan(0);
	}

}