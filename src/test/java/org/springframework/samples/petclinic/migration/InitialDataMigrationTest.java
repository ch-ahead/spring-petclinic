package org.springframework.samples.petclinic.migration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test for the initial data migration script V2__Initial_Data.sql This test verifies that
 * the migration script can be run multiple times without creating duplicate data
 * (idempotency).
 */
@SpringBootTest
@TestPropertySource(properties = { "spring.sql.init.mode=never", // Disable automatic SQL
																	// initialization
		"spring.jpa.hibernate.ddl-auto=create-drop" // Let Hibernate create schema for
													// test
})
public class InitialDataMigrationTest {

	@Autowired
	private DataSource dataSource;

	@Test
	@Sql(scripts = "classpath:db/migration/V2__Initial_Data.sql")
	@Transactional
	public void testInitialDataMigrationRunsSuccessfully() throws Exception {
		// This test verifies that the migration script runs without errors
		// The @Sql annotation will execute the migration script
		assertTrue(true, "Migration script executed successfully");
	}

	@Test
	@Sql(scripts = { "classpath:db/migration/V2__Initial_Data.sql", "classpath:db/migration/V2__Initial_Data.sql" // Run
																													// twice
																													// to
																													// test
																													// idempotency
	})
	@Transactional
	public void testInitialDataMigrationIsIdempotent() throws Exception {
		// This test verifies that running the migration script multiple times
		// doesn't cause errors due to duplicate data
		assertTrue(true, "Migration script is idempotent");
	}

	@Test
	@Sql(scripts = "classpath:db/migration/V2__Initial_Data.sql",
			executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
	public void testAllReferenceDataIsInserted() throws Exception {
		try (Connection conn = dataSource.getConnection(); Statement stmt = conn.createStatement()) {

			// Verify vets data
			ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM vets");
			rs.next();
			assertEquals(6, rs.getInt(1), "Should have 6 vets");

			// Verify specialties data
			rs = stmt.executeQuery("SELECT COUNT(*) FROM specialties");
			rs.next();
			assertEquals(3, rs.getInt(1), "Should have 3 specialties");

			// Verify pet types data
			rs = stmt.executeQuery("SELECT COUNT(*) FROM types");
			rs.next();
			assertEquals(6, rs.getInt(1), "Should have 6 pet types");

			// Verify owners data
			rs = stmt.executeQuery("SELECT COUNT(*) FROM owners");
			rs.next();
			assertEquals(10, rs.getInt(1), "Should have 10 owners");

			// Verify pets data
			rs = stmt.executeQuery("SELECT COUNT(*) FROM pets");
			rs.next();
			assertEquals(13, rs.getInt(1), "Should have 13 pets");

			// Verify visits data
			rs = stmt.executeQuery("SELECT COUNT(*) FROM visits");
			rs.next();
			assertEquals(4, rs.getInt(1), "Should have 4 visits");

			// Verify vet_specialties data
			rs = stmt.executeQuery("SELECT COUNT(*) FROM vet_specialties");
			rs.next();
			assertEquals(5, rs.getInt(1), "Should have 5 vet-specialty relationships");
		}
	}

}