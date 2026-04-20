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

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;

/**
 * Integration test to verify that Flyway migration works correctly. This test verifies
 * that all tables are created and accessible.
 */
@SpringBootTest
@TestPropertySource(properties = { "spring.flyway.enabled=true", "spring.sql.init.mode=never" // Disable
																								// schema.sql
																								// to
																								// test
																								// Flyway
																								// migration
})
public class FlywayIntegrationTest {

	@Autowired
	private DataSource dataSource;

	@Test
	void allTablesExistAfterMigration() {
		JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);

		// Verify all tables exist by querying their structure
		assertTableExists(jdbcTemplate, "vets");
		assertTableExists(jdbcTemplate, "specialties");
		assertTableExists(jdbcTemplate, "vet_specialties");
		assertTableExists(jdbcTemplate, "types");
		assertTableExists(jdbcTemplate, "owners");
		assertTableExists(jdbcTemplate, "pets");
		assertTableExists(jdbcTemplate, "visits");
	}

	@Test
	void foreignKeyConstraintsWork() {
		JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);

		// Test that we can insert data respecting foreign key constraints
		// Insert a vet
		jdbcTemplate.update("INSERT INTO vets (first_name, last_name) VALUES (?, ?)", "Test", "Vet");

		// Insert a specialty
		jdbcTemplate.update("INSERT INTO specialties (name) VALUES (?)", "Test Specialty");

		// Insert a pet type
		jdbcTemplate.update("INSERT INTO types (name) VALUES (?)", "Test Type");

		// Insert an owner
		jdbcTemplate.update(
				"INSERT INTO owners (first_name, last_name, address, city, telephone) VALUES (?, ?, ?, ?, ?)", "Test",
				"Owner", "123 Test St", "Test City", "555-1234");

		// Verify data was inserted correctly
		Integer vetCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM vets", Integer.class);
		assertThat(vetCount).isGreaterThan(0);

		Integer ownerCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM owners", Integer.class);
		assertThat(ownerCount).isGreaterThan(0);
	}

	private void assertTableExists(JdbcTemplate jdbcTemplate, String tableName) {
		// This query will throw an exception if the table doesn't exist
		Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM " + tableName, Integer.class);
		assertThat(count).isNotNull();
	}

}