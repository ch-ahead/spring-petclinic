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

import javax.sql.DataSource;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Tests for Flyway database migration functionality.
 */
@SpringBootTest
public class FlywayMigrationTest {

	@Autowired
	private DataSource dataSource;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Test
	void flywayMigrationsAreApplied() {
		Flyway flyway = Flyway.configure().dataSource(dataSource).load();
		MigrationInfo[] migrations = flyway.info().all();

		// Should have at least 2 migrations (schema and data)
		assertThat(migrations).hasSizeGreaterThanOrEqualTo(2);

		// All migrations should be applied successfully
		for (MigrationInfo migration : migrations) {
			if (migration.getVersion() != null) {
				assertThat(migration.getState().isApplied()).isTrue();
			}
		}
	}

	@Test
	void databaseSchemaIsCreated() {
		// Verify that all expected tables exist
		String[] expectedTables = { "vets", "specialties", "vet_specialties", "types", "owners", "pets", "visits" };

		for (String table : expectedTables) {
			Integer count = jdbcTemplate.queryForObject(
					"SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = UPPER(?)", Integer.class, table);
			assertThat(count).isEqualTo(1);
		}
	}

	@Test
	void initialDataIsLoaded() {
		// Verify that initial data is present
		Integer vetCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM vets", Integer.class);
		assertThat(vetCount).isGreaterThan(0);

		Integer ownerCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM owners", Integer.class);
		assertThat(ownerCount).isGreaterThan(0);

		Integer petCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM pets", Integer.class);
		assertThat(petCount).isGreaterThan(0);
	}

	@Test
	void migrationVersionsAreCorrect() {
		Flyway flyway = Flyway.configure().dataSource(dataSource).load();
		MigrationInfo[] migrations = flyway.info().applied();

		// Should have V1 (schema) and V2 (data) migrations
		boolean hasV1 = false;
		boolean hasV2 = false;

		for (MigrationInfo migration : migrations) {
			if (migration.getVersion() != null) {
				String version = migration.getVersion().getVersion();
				if ("1".equals(version)) {
					hasV1 = true;
					// Flyway converts underscores to spaces in descriptions
					assertThat(migration.getDescription()).contains("Initial schema");
				}
				else if ("2".equals(version)) {
					hasV2 = true;
					// Flyway converts underscores to spaces in descriptions
					assertThat(migration.getDescription()).contains("Initial data");
				}
			}
		}

		assertThat(hasV1).isTrue();
		assertThat(hasV2).isTrue();
	}

}