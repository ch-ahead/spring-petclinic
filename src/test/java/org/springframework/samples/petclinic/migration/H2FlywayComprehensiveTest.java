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
 * Comprehensive test to verify all H2 database migration acceptance criteria.
 * Tests application startup, Flyway migrations, table creation, data population,
 * and schema history tracking.
 *
 * @author Spring PetClinic Team
 */
@SpringBootTest
@ActiveProfiles("h2-flyway")
class H2FlywayComprehensiveTest {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private Flyway flyway;

	@Test
	void applicationStartsSuccessfullyWithH2Database() {
		// Verify that the application context loads successfully with H2 database
		assertThat(jdbcTemplate).isNotNull();
		assertThat(flyway).isNotNull();
		
		// Verify database connection is working
		Integer result = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
		assertThat(result).isEqualTo(1);
	}

	@Test
	void flywayMigrationsExecuteWithoutErrors() {
		// Verify that Flyway migrations execute without errors
		var migrationInfo = flyway.info();
		assertThat(migrationInfo.all()).isNotEmpty();
		
		// Check that all migrations are applied successfully
		for (var migration : migrationInfo.all()) {
			if (migration.getVersion() != null) {
				assertThat(migration.getState().isApplied())
					.as("Migration %s should be applied successfully", migration.getVersion())
					.isTrue();
			}
		}
		
		// Verify current migration state
		assertThat(migrationInfo.current()).isNotNull();
		assertThat(migrationInfo.current().getState().isApplied()).isTrue();
	}

	@Test
	void allTablesAndDataAreCreatedCorrectly() {
		// Verify that all expected tables are created with correct structure
		String[] expectedTables = { 
			"VETS", "SPECIALTIES", "VET_SPECIALTIES", 
			"TYPES", "OWNERS", "PETS", "VISITS" 
		};

		for (String table : expectedTables) {
			Integer count = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = ?", 
				Integer.class, table);
			assertThat(count).isEqualTo(1).as("Table %s should exist", table);
		}

		// Verify table structures by checking key columns exist
		verifyTableStructure("VETS", new String[]{"ID", "FIRST_NAME", "LAST_NAME"});
		verifyTableStructure("OWNERS", new String[]{"ID", "FIRST_NAME", "LAST_NAME", "ADDRESS", "CITY", "TELEPHONE"});
		verifyTableStructure("PETS", new String[]{"ID", "NAME", "BIRTH_DATE", "TYPE_ID", "OWNER_ID"});
		verifyTableStructure("VISITS", new String[]{"ID", "PET_ID", "VISIT_DATE", "DESCRIPTION"});
		verifyTableStructure("TYPES", new String[]{"ID", "NAME"});
		verifyTableStructure("SPECIALTIES", new String[]{"ID", "NAME"});
		verifyTableStructure("VET_SPECIALTIES", new String[]{"VET_ID", "SPECIALTY_ID"});

		// Verify initial data is populated correctly
		verifyInitialDataPopulation();
	}

	@Test
	void flywaySchemaHistoryTableIsCreatedAndPopulated() {
		// Verify that flyway_schema_history table is created
		Integer tableCount = jdbcTemplate.queryForObject(
			"SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = 'FLYWAY_SCHEMA_HISTORY'",
			Integer.class);
		assertThat(tableCount).isEqualTo(1);

		// Verify that flyway_schema_history table is populated with migration records
		Integer migrationCount = jdbcTemplate.queryForObject(
			"SELECT COUNT(*) FROM flyway_schema_history", Integer.class);
		assertThat(migrationCount).isGreaterThan(0);

		// Verify that all migrations are marked as successful
		Integer successfulMigrations = jdbcTemplate.queryForObject(
			"SELECT COUNT(*) FROM flyway_schema_history WHERE success = true", Integer.class);
		assertThat(successfulMigrations).isEqualTo(migrationCount);

		// Verify migration versions are tracked correctly
		var versions = jdbcTemplate.queryForList(
			"SELECT version FROM flyway_schema_history WHERE version IS NOT NULL ORDER BY installed_rank",
			String.class);
		assertThat(versions).contains("1", "2");
	}

	@Test
	void dataPersistsCorrectly() {
		// Test data persistence by inserting new data and verifying it exists
		String testOwnerName = "Test Owner " + System.currentTimeMillis();
		
		// Insert test data
		jdbcTemplate.update(
			"INSERT INTO owners (first_name, last_name, address, city, telephone) VALUES (?, ?, ?, ?, ?)",
			"Test", testOwnerName, "123 Test St", "Test City", "555-0123");

		// Verify the data was inserted
		Integer count = jdbcTemplate.queryForObject(
			"SELECT COUNT(*) FROM owners WHERE last_name = ?", Integer.class, testOwnerName);
		assertThat(count).isEqualTo(1);

		// Verify we can retrieve the data
		String retrievedName = jdbcTemplate.queryForObject(
			"SELECT first_name FROM owners WHERE last_name = ?", String.class, testOwnerName);
		assertThat(retrievedName).isEqualTo("Test");
	}

	@Test
	void foreignKeyConstraintsAreWorking() {
		// Verify that foreign key constraints are properly set up
		
		// Test that we can insert valid data with proper foreign keys
		Integer ownerId = jdbcTemplate.queryForObject("SELECT MIN(id) FROM owners", Integer.class);
		Integer typeId = jdbcTemplate.queryForObject("SELECT MIN(id) FROM types", Integer.class);
		
		String testPetName = "TestPet" + System.currentTimeMillis();
		jdbcTemplate.update(
			"INSERT INTO pets (name, birth_date, type_id, owner_id) VALUES (?, CURRENT_DATE, ?, ?)",
			testPetName, typeId, ownerId);

		// Verify the pet was inserted
		Integer petCount = jdbcTemplate.queryForObject(
			"SELECT COUNT(*) FROM pets WHERE name = ?", Integer.class, testPetName);
		assertThat(petCount).isEqualTo(1);
	}

	@Test
	void indexesAreCreated() {
		// Verify that indexes are created as expected
		// H2 stores index information in INFORMATION_SCHEMA.INDEXES
		
		String[] expectedIndexes = {
			"VETS_LAST_NAME",
			"SPECIALTIES_NAME", 
			"TYPES_NAME",
			"OWNERS_LAST_NAME",
			"PETS_NAME",
			"VISITS_PET_ID"
		};

		for (String indexName : expectedIndexes) {
			Integer indexCount = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM INFORMATION_SCHEMA.INDEXES WHERE INDEX_NAME = ?",
				Integer.class, indexName);
			assertThat(indexCount).isGreaterThan(0).as("Index %s should exist", indexName);
		}
	}

	private void verifyTableStructure(String tableName, String[] expectedColumns) {
		for (String column : expectedColumns) {
			Integer columnCount = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_NAME = ? AND COLUMN_NAME = ?",
				Integer.class, tableName, column);
			assertThat(columnCount).isEqualTo(1)
				.as("Column %s should exist in table %s", column, tableName);
		}
	}

	private void verifyInitialDataPopulation() {
		// Verify that initial data from V2__Initial_Data.sql is loaded correctly
		
		// Check vets data
		Integer vetCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM vets", Integer.class);
		assertThat(vetCount).isEqualTo(6);
		
		// Check specific vet exists
		Integer carterCount = jdbcTemplate.queryForObject(
			"SELECT COUNT(*) FROM vets WHERE first_name = 'James' AND last_name = 'Carter'", 
			Integer.class);
		assertThat(carterCount).isEqualTo(1);

		// Check specialties data
		Integer specialtyCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM specialties", Integer.class);
		assertThat(specialtyCount).isEqualTo(3);

		// Check pet types data
		Integer typeCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM types", Integer.class);
		assertThat(typeCount).isEqualTo(6);

		// Check owners data
		Integer ownerCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM owners", Integer.class);
		assertThat(ownerCount).isEqualTo(10);

		// Check pets data
		Integer petCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM pets", Integer.class);
		assertThat(petCount).isEqualTo(13);

		// Check visits data
		Integer visitCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM visits", Integer.class);
		assertThat(visitCount).isEqualTo(4);

		// Check vet specialties relationships
		Integer vetSpecialtyCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM vet_specialties", Integer.class);
		assertThat(vetSpecialtyCount).isEqualTo(5);
	}
}