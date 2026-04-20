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

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

/**
 * Test to verify Flyway configuration and migration execution.
 */
@SpringBootTest
@TestPropertySource(properties = { "spring.flyway.enabled=true", "spring.sql.init.mode=never" // Disable
																								// schema.sql
																								// to
																								// test
																								// Flyway
																								// migration
})
public class FlywayConfigurationTest {

	@Autowired
	private Flyway flyway;

	@Test
	void flywayIsConfigured() {
		assertThat(flyway).isNotNull();
	}

	@Test
	void initialMigrationIsApplied() {
		MigrationInfo[] migrations = flyway.info().all();
		assertThat(migrations).isNotEmpty();

		// Check that V1__Initial_Schema migration exists and is applied
		MigrationInfo initialMigration = migrations[0];
		assertThat(initialMigration.getVersion().toString()).isEqualTo("1");
		assertThat(initialMigration.getDescription()).isEqualTo("Initial Schema");
		assertThat(initialMigration.getState().isApplied()).isTrue();
	}

}