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
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.samples.petclinic.PetClinicApplication;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration test to verify Flyway migrations work correctly. Uses H2 in MySQL mode to
 * test MySQL-specific syntax without requiring actual MySQL.
 */
@SpringBootTest
@ActiveProfiles("test")
@TestPropertySource(
		properties = { "spring.datasource.url=jdbc:h2:mem:testdb;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
				"spring.datasource.username=sa", "spring.datasource.password=",
				"spring.datasource.driver-class-name=org.h2.Driver", "spring.flyway.enabled=true",
				"spring.flyway.locations=classpath:db/migration", "spring.flyway.baseline-on-migrate=true",
				"spring.flyway.baseline-version=0" })
class FlywayMigrationIntegrationTest {

	@Configuration
	@Import(PetClinicApplication.class)
	static class TestConfiguration {

		// Test configuration that imports only the main application

	}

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
		String[] expectedTables = { "VETS", "SPECIALTIES", "VET_SPECIALTIES", "TYPES", "OWNERS", "PETS", "VISITS" };

		for (String table : expectedTables) {
			Integer count = jdbcTemplate.queryForObject(
					"SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = ?", Integer.class, table);
			assertThat(count).as("Table %s should exist", table).isEqualTo(1);
		}
	}

	@Test
	void shouldHaveFlywaySchemaHistoryTable() {
		// Verify Flyway schema history table exists
		Integer count = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = 'FLYWAY_SCHEMA_HISTORY'",
				Integer.class);
		assertThat(count).as("flyway_schema_history table should exist").isEqualTo(1);

		// Verify migration history is tracked
		Integer migrationCount = jdbcTemplate
			.queryForObject("SELECT COUNT(*) FROM FLYWAY_SCHEMA_HISTORY WHERE SUCCESS = TRUE", Integer.class);
		assertThat(migrationCount).as("Should have successful migrations recorded").isGreaterThan(0);
	}

	@Test
	void shouldHaveInitialDataLoaded() {
		// Verify sample data is loaded
		Integer vetCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM VETS", Integer.class);
		assertThat(vetCount).as("Should have vets data").isGreaterThan(0);

		Integer ownerCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM OWNERS", Integer.class);
		assertThat(ownerCount).as("Should have owners data").isGreaterThan(0);

		Integer petCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM PETS", Integer.class);
		assertThat(petCount).as("Should have pets data").isGreaterThan(0);

		Integer typeCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM TYPES", Integer.class);
		assertThat(typeCount).as("Should have pet types data").isGreaterThan(0);
	}

	@Test
	void shouldMaintainDataIntegrityConstraints() {
		// Test foreign key constraints work
		Integer petWithOwner = jdbcTemplate
			.queryForObject("SELECT COUNT(*) FROM PETS P JOIN OWNERS O ON P.OWNER_ID = O.ID", Integer.class);
		assertThat(petWithOwner).as("Pets should be linked to owners").isGreaterThan(0);

		Integer petWithType = jdbcTemplate
			.queryForObject("SELECT COUNT(*) FROM PETS P JOIN TYPES T ON P.TYPE_ID = T.ID", Integer.class);
		assertThat(petWithType).as("Pets should be linked to types").isGreaterThan(0);

		Integer vetWithSpecialty = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM VET_SPECIALTIES VS JOIN VETS V ON VS.VET_ID = V.ID JOIN SPECIALTIES S ON VS.SPECIALTY_ID = S.ID",
				Integer.class);
		assertThat(vetWithSpecialty).as("Vet specialties should be properly linked").isGreaterThan(0);
	}

	@Test
	void shouldVerifySpecificDataContent() {
		// Verify specific data was inserted correctly
		Integer jamesCarter = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM VETS WHERE FIRST_NAME = 'James' AND LAST_NAME = 'Carter'", Integer.class);
		assertThat(jamesCarter).as("Should have James Carter vet").isEqualTo(1);

		Integer radiologySpecialty = jdbcTemplate
			.queryForObject("SELECT COUNT(*) FROM SPECIALTIES WHERE NAME = 'radiology'", Integer.class);
		assertThat(radiologySpecialty).as("Should have radiology specialty").isEqualTo(1);

		Integer catType = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM TYPES WHERE NAME = 'cat'", Integer.class);
		assertThat(catType).as("Should have cat pet type").isEqualTo(1);
	}

}