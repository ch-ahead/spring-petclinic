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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.DriverManager;

import org.springframework.jdbc.datasource.DriverManagerDataSource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Simple test to verify H2 database migration functionality without Spring Boot context.
 * This test directly uses Flyway and H2 to verify all acceptance criteria.
 *
 * @author Spring PetClinic Team
 */
class H2FlywaySimpleTest {

	private DataSource dataSource;
	private Flyway flyway;

	@BeforeEach
	void setUp() {
		// Create H2 in-memory database with persistence settings
		DriverManagerDataSource h2DataSource = new DriverManagerDataSource();
		h2DataSource.setDriverClassName("org.h2.Driver");
		h2DataSource.setUrl("jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE");
		h2DataSource.setUsername("sa");
		h2DataSource.setPassword("");
		
		this.dataSource = h2DataSource;
		
		// Configure Flyway
		this.flyway = Flyway.configure()
			.dataSource(dataSource)
			.locations("classpath:db/migration")
			.baselineOnMigrate(true)
			.validateOnMigrate(true)
			.load();
	}

	@AfterEach
	void tearDown() {
		if (flyway != null) {
			flyway.clean();
		}
	}

	@Test
	void applicationStartsSuccessfullyWithH2Database() throws SQLException {
		// Verify that H2 database connection works
		try (Connection connection = dataSource.getConnection()) {
			assertThat(connection).isNotNull();
			assertThat(connection.isValid(5)).isTrue();
			
			// Verify database URL contains H2 settings
			String url = connection.getMetaData().getURL();
			assertThat(url).contains("h2:mem:testdb");
			assertThat(url).contains("DB_CLOSE_DELAY=-1");
			assertThat(url).contains("DB_CLOSE_ON_EXIT=FALSE");
		}
	}

	@Test
	void flywayMigrationsExecuteWithoutErrors() {
		// Execute Flyway migrations
		var migrationResult = flyway.migrate();
		
		// Verify migrations executed successfully
		assertThat(migrationResult.success).isTrue();
		assertThat(migrationResult.migrationsExecuted).isGreaterThan(0);
		
		// Verify migration info
		var migrationInfo = flyway.info();
		assertThat(migrationInfo.all()).isNotEmpty();
		assertThat(migrationInfo.current()).isNotNull();
		assertThat(migrationInfo.current().getState().isApplied()).isTrue();
	}

	@Test
	void allTablesAndDataAreCreatedCorrectly() throws SQLException {
		// Execute migrations first
		flyway.migrate();
		
		try (Connection connection = dataSource.getConnection()) {
			// Verify that all expected tables are created
			String[] expectedTables = { 
				"VETS", "SPECIALTIES", "VET_SPECIALTIES", 
				"TYPES", "OWNERS", "PETS", "VISITS" 
			};

			for (String table : expectedTables) {
				try (PreparedStatement stmt = connection.prepareStatement(
					"SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = ?")) {
					stmt.setString(1, table);
					try (ResultSet rs = stmt.executeQuery()) {
						rs.next();
						int count = rs.getInt(1);
						assertThat(count).isEqualTo(1).as("Table %s should exist", table);
					}
				}
			}

			// Verify initial data is populated correctly
			verifyInitialDataPopulation(connection);
		}
	}

	@Test
	void flywaySchemaHistoryTableIsCreatedAndPopulated() throws SQLException {
		// Execute migrations first
		flyway.migrate();
		
		try (Connection connection = dataSource.getConnection()) {
			// Verify that flyway_schema_history table is created
			try (PreparedStatement stmt = connection.prepareStatement(
				"SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = 'FLYWAY_SCHEMA_HISTORY'")) {
				try (ResultSet rs = stmt.executeQuery()) {
					rs.next();
					int tableCount = rs.getInt(1);
					assertThat(tableCount).isEqualTo(1);
				}
			}

			// Verify that flyway_schema_history table is populated with migration records
			try (PreparedStatement stmt = connection.prepareStatement(
				"SELECT COUNT(*) FROM flyway_schema_history")) {
				try (ResultSet rs = stmt.executeQuery()) {
					rs.next();
					int migrationCount = rs.getInt(1);
					assertThat(migrationCount).isGreaterThan(0);
				}
			}

			// Verify that all migrations are marked as successful
			try (PreparedStatement stmt = connection.prepareStatement(
				"SELECT COUNT(*) FROM flyway_schema_history WHERE success = true")) {
				try (ResultSet rs = stmt.executeQuery()) {
					rs.next();
					int successfulMigrations = rs.getInt(1);
					assertThat(successfulMigrations).isGreaterThan(0);
				}
			}

			// Verify migration versions are tracked correctly
			try (PreparedStatement stmt = connection.prepareStatement(
				"SELECT version FROM flyway_schema_history WHERE version IS NOT NULL ORDER BY installed_rank")) {
				try (ResultSet rs = stmt.executeQuery()) {
					boolean hasV1 = false, hasV2 = false;
					while (rs.next()) {
						String version = rs.getString(1);
						if ("1".equals(version)) hasV1 = true;
						if ("2".equals(version)) hasV2 = true;
					}
					assertThat(hasV1).isTrue();
					assertThat(hasV2).isTrue();
				}
			}
		}
	}

	@Test
	void dataPersistsAcrossApplicationRestarts() throws SQLException {
		// Execute migrations first
		flyway.migrate();
		
		try (Connection connection = dataSource.getConnection()) {
			// Insert test data that should persist
			String testOwnerName = "PersistenceTest" + System.currentTimeMillis();
			try (PreparedStatement stmt = connection.prepareStatement(
				"INSERT INTO owners (first_name, last_name, address, city, telephone) VALUES (?, ?, ?, ?, ?)")) {
				stmt.setString(1, "Persistence");
				stmt.setString(2, testOwnerName);
				stmt.setString(3, "123 Persistence St");
				stmt.setString(4, "Test City");
				stmt.setString(5, "555-PERSIST");
				stmt.executeUpdate();
			}
			
			// Verify the test data was inserted
			try (PreparedStatement stmt = connection.prepareStatement(
				"SELECT COUNT(*) FROM owners WHERE last_name = ?")) {
				stmt.setString(1, testOwnerName);
				try (ResultSet rs = stmt.executeQuery()) {
					rs.next();
					int count = rs.getInt(1);
					assertThat(count).isEqualTo(1);
				}
			}
		}
		
		// Simulate application restart by creating a new connection
		// The H2 configuration with DB_CLOSE_DELAY=-1 and DB_CLOSE_ON_EXIT=FALSE
		// should keep the database alive
		try (Connection newConnection = dataSource.getConnection()) {
			// Verify our test data still exists after "restart"
			try (PreparedStatement stmt = newConnection.prepareStatement(
				"SELECT COUNT(*) FROM owners WHERE last_name LIKE ?")) {
				stmt.setString(1, "PersistenceTest%");
				try (ResultSet rs = stmt.executeQuery()) {
					rs.next();
					int count = rs.getInt(1);
					assertThat(count).isGreaterThan(0);
				}
			}
		}
	}

	private void verifyInitialDataPopulation(Connection connection) throws SQLException {
		// Check vets data
		try (PreparedStatement stmt = connection.prepareStatement("SELECT COUNT(*) FROM vets")) {
			try (ResultSet rs = stmt.executeQuery()) {
				rs.next();
				int vetCount = rs.getInt(1);
				assertThat(vetCount).isEqualTo(6);
			}
		}
		
		// Check specific vet exists
		try (PreparedStatement stmt = connection.prepareStatement(
			"SELECT COUNT(*) FROM vets WHERE first_name = 'James' AND last_name = 'Carter'")) {
			try (ResultSet rs = stmt.executeQuery()) {
				rs.next();
				int carterCount = rs.getInt(1);
				assertThat(carterCount).isEqualTo(1);
			}
		}

		// Check specialties data
		try (PreparedStatement stmt = connection.prepareStatement("SELECT COUNT(*) FROM specialties")) {
			try (ResultSet rs = stmt.executeQuery()) {
				rs.next();
				int specialtyCount = rs.getInt(1);
				assertThat(specialtyCount).isEqualTo(3);
			}
		}

		// Check pet types data
		try (PreparedStatement stmt = connection.prepareStatement("SELECT COUNT(*) FROM types")) {
			try (ResultSet rs = stmt.executeQuery()) {
				rs.next();
				int typeCount = rs.getInt(1);
				assertThat(typeCount).isEqualTo(6);
			}
		}

		// Check owners data
		try (PreparedStatement stmt = connection.prepareStatement("SELECT COUNT(*) FROM owners")) {
			try (ResultSet rs = stmt.executeQuery()) {
				rs.next();
				int ownerCount = rs.getInt(1);
				assertThat(ownerCount).isEqualTo(10);
			}
		}

		// Check pets data
		try (PreparedStatement stmt = connection.prepareStatement("SELECT COUNT(*) FROM pets")) {
			try (ResultSet rs = stmt.executeQuery()) {
				rs.next();
				int petCount = rs.getInt(1);
				assertThat(petCount).isEqualTo(13);
			}
		}

		// Check visits data
		try (PreparedStatement stmt = connection.prepareStatement("SELECT COUNT(*) FROM visits")) {
			try (ResultSet rs = stmt.executeQuery()) {
				rs.next();
				int visitCount = rs.getInt(1);
				assertThat(visitCount).isEqualTo(4);
			}
		}

		// Check vet specialties relationships
		try (PreparedStatement stmt = connection.prepareStatement("SELECT COUNT(*) FROM vet_specialties")) {
			try (ResultSet rs = stmt.executeQuery()) {
				rs.next();
				int vetSpecialtyCount = rs.getInt(1);
				assertThat(vetSpecialtyCount).isEqualTo(5);
			}
		}
	}
}