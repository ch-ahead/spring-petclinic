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

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Flyway migrations with H2 database.
 *
 * @author Spring PetClinic Team
 */
@SpringBootTest
@ActiveProfiles("h2-flyway")
class FlywayMigrationTests {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private Flyway flyway;

	@Test
	void flywayMigrationsExecuteSuccessfully() {
		// Verify that Flyway migrations have been executed
		var migrationInfo = flyway.info();
		assertThat(migrationInfo.all()).isNotEmpty();
		assertThat(migrationInfo.current()).isNotNull();
		assertThat(migrationInfo.current().getState().isApplied()).isTrue();
	}

	@Test
	void flywaySchemaHistoryTableExists() {
		// Verify that flyway_schema_history table is created and populated
		Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM flyway_schema_history", Integer.class);
		assertThat(count).isGreaterThan(0);
	}

	@Test
	void allTablesAreCreated() {
		// Verify that all expected tables are created
		String[] expectedTables = { "vets", "specialties", "vet_specialties", "types", "owners", "pets", "visits" };

		for (String table : expectedTables) {
			Integer count = jdbcTemplate.queryForObject(
					"SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = UPPER(?)", Integer.class, table);
			assertThat(count).isEqualTo(1).as("Table %s should exist", table);
		}
	}

	@Test
	void dataIsPopulated() {
		// Verify that initial data is loaded
		Integer vetCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM vets", Integer.class);
		Integer ownerCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM owners", Integer.class);
		Integer petCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM pets", Integer.class);

		assertThat(vetCount).isGreaterThan(0);
		assertThat(ownerCount).isGreaterThan(0);
		assertThat(petCount).isGreaterThan(0);
	}

	@Test
	void migrationVersionIsTracked() {
		// Verify that migration version is properly tracked
		String version = jdbcTemplate.queryForObject(
				"SELECT version FROM flyway_schema_history WHERE success = true ORDER BY installed_rank DESC LIMIT 1",
				String.class);
		assertThat(version).isNotNull();
		assertThat(version).matches("\\d+(\\.\\d+)*");
	}

}