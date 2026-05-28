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
import org.flywaydb.core.api.MigrationState;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Tests for validating Flyway migrations in CI/CD pipeline. These tests ensure that
 * migrations are valid and can be applied successfully.
 */
@SpringBootTest
public class FlywayValidationTest {

	@Autowired
	private DataSource dataSource;

	@Test
	void validateMigrations() {
		Flyway flyway = Flyway.configure().dataSource(dataSource).load();

		// Validate all migrations without applying them
		flyway.validate();

		// Get migration info
		MigrationInfo[] migrations = flyway.info().all();

		// Ensure we have migrations
		assertThat(migrations).isNotEmpty();

		// Check that all migrations are in valid state
		for (MigrationInfo migration : migrations) {
			if (migration.getVersion() != null) {
				MigrationState state = migration.getState();
				assertThat(state).isIn(MigrationState.SUCCESS, MigrationState.PENDING);
			}
		}
	}

	@Test
	void checkMigrationNaming() {
		Flyway flyway = Flyway.configure().dataSource(dataSource).load();
		MigrationInfo[] migrations = flyway.info().all();

		for (MigrationInfo migration : migrations) {
			if (migration.getVersion() != null) {
				// Check that migration files follow naming convention
				String script = migration.getScript();
				assertThat(script).matches("V\\d+__.*\\.sql");

				// Check that description is meaningful
				String description = migration.getDescription();
				assertThat(description).isNotBlank();
				assertThat(description.length()).isGreaterThan(5);
			}
		}
	}

	@Test
	void checkMigrationOrder() {
		Flyway flyway = Flyway.configure().dataSource(dataSource).load();
		MigrationInfo[] migrations = flyway.info().all();

		// Filter out baseline and repeatable migrations
		MigrationInfo[] versionedMigrations = java.util.Arrays.stream(migrations)
			.filter(m -> m.getVersion() != null)
			.toArray(MigrationInfo[]::new);

		// Check that migrations are in order
		for (int i = 1; i < versionedMigrations.length; i++) {
			int currentVersion = Integer.parseInt(versionedMigrations[i].getVersion().getVersion());
			int previousVersion = Integer.parseInt(versionedMigrations[i - 1].getVersion().getVersion());
			assertThat(currentVersion).isGreaterThan(previousVersion);
		}
	}

}