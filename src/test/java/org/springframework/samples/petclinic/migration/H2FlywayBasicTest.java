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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Basic test to verify H2 database with Flyway migrations works.
 *
 * @author Spring PetClinic Team
 */
@SpringBootTest
@ActiveProfiles("h2-flyway")
class H2FlywayBasicTest {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Test
	void applicationStartsWithH2AndFlyway() {
		// Verify that the application context loads successfully
		assertThat(jdbcTemplate).isNotNull();
	}

	@Test
	void flywaySchemaHistoryTableExists() {
		// Verify that flyway_schema_history table exists
		Integer count = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = 'FLYWAY_SCHEMA_HISTORY'",
				Integer.class);
		assertThat(count).isEqualTo(1);
	}

	@Test
	void basicTablesExist() {
		// Verify that basic tables exist
		Integer vetTableCount = jdbcTemplate
			.queryForObject("SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = 'VETS'", Integer.class);
		assertThat(vetTableCount).isEqualTo(1);

		Integer ownerTableCount = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = 'OWNERS'", Integer.class);
		assertThat(ownerTableCount).isEqualTo(1);
	}

	@Test
	void basicDataExists() {
		// Verify that basic data exists
		Integer vetCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM vets", Integer.class);
		assertThat(vetCount).isGreaterThan(0);

		Integer ownerCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM owners", Integer.class);
		assertThat(ownerCount).isGreaterThan(0);
	}

}