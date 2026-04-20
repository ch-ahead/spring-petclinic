package org.springframework.samples.petclinic.migration;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class to verify the data migration from H2 data.sql to V2__Initial_Data.sql
 * Validates all acceptance criteria for the migration task.
 */
@SpringBootTest
@TestPropertySource(locations = "classpath:application-test.properties")
public class DataMigrationTest {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Test
	public void testMigrationFileExists() {
		// Verify V2__Initial_Data.sql file exists in db/migration directory
		Path migrationFile = Paths.get("src/main/resources/db/migration/V2__Initial_Data.sql");
		assertTrue(Files.exists(migrationFile), "V2__Initial_Data.sql file should exist in db/migration directory");
	}

	@Test
	public void testMigrationScriptContent() throws IOException {
		// Read the migration file content
		Path migrationFile = Paths.get("src/main/resources/db/migration/V2__Initial_Data.sql");
		String content = Files.readString(migrationFile);

		// Verify script uses MERGE statements for idempotency (H2 equivalent of INSERT
		// IGNORE)
		assertTrue(content.contains("MERGE INTO"), "Migration script should use MERGE statements for idempotency");

		// Verify it handles duplicate key conflicts gracefully with KEY() clause
		assertTrue(content.contains("KEY("), "Migration script should use KEY() clause to handle duplicate conflicts");

		// Verify all expected tables are included
		assertTrue(content.contains("MERGE INTO vets"), "Should include vets data");
		assertTrue(content.contains("MERGE INTO specialties"), "Should include specialties data");
		assertTrue(content.contains("MERGE INTO vet_specialties"), "Should include vet_specialties data");
		assertTrue(content.contains("MERGE INTO types"), "Should include types data");
		assertTrue(content.contains("MERGE INTO owners"), "Should include owners data");
		assertTrue(content.contains("MERGE INTO pets"), "Should include pets data");
		assertTrue(content.contains("MERGE INTO visits"), "Should include visits data");
	}

	@Test
	public void testAllReferenceDataMigrated() {
		// Execute the migration script and verify data counts match original data.sql

		// Count vets (should be 6)
		Integer vetCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM vets", Integer.class);
		assertEquals(6, vetCount, "Should have 6 vets migrated");

		// Count specialties (should be 3)
		Integer specialtyCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM specialties", Integer.class);
		assertEquals(3, specialtyCount, "Should have 3 specialties migrated");

		// Count vet_specialties relationships (should be 5)
		Integer vetSpecialtyCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM vet_specialties", Integer.class);
		assertEquals(5, vetSpecialtyCount, "Should have 5 vet-specialty relationships migrated");

		// Count types (should be 6)
		Integer typeCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM types", Integer.class);
		assertEquals(6, typeCount, "Should have 6 pet types migrated");

		// Count owners (should be 10)
		Integer ownerCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM owners", Integer.class);
		assertEquals(10, ownerCount, "Should have 10 owners migrated");

		// Count pets (should be 13)
		Integer petCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM pets", Integer.class);
		assertEquals(13, petCount, "Should have 13 pets migrated");

		// Count visits (should be 4)
		Integer visitCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM visits", Integer.class);
		assertEquals(4, visitCount, "Should have 4 visits migrated");
	}

	@Test
	public void testSpecificDataIntegrity() {
		// Verify specific data points to ensure correct migration

		// Check specific vet
		List<Map<String, Object>> vets = jdbcTemplate
			.queryForList("SELECT first_name, last_name FROM vets WHERE id = 1");
		assertEquals(1, vets.size());
		assertEquals("James", vets.get(0).get("first_name"));
		assertEquals("Carter", vets.get(0).get("last_name"));

		// Check specific specialty
		List<Map<String, Object>> specialties = jdbcTemplate.queryForList("SELECT name FROM specialties WHERE id = 1");
		assertEquals(1, specialties.size());
		assertEquals("radiology", specialties.get(0).get("name"));

		// Check specific owner
		List<Map<String, Object>> owners = jdbcTemplate
			.queryForList("SELECT first_name, last_name, city FROM owners WHERE id = 1");
		assertEquals(1, owners.size());
		assertEquals("George", owners.get(0).get("first_name"));
		assertEquals("Franklin", owners.get(0).get("last_name"));
		assertEquals("Madison", owners.get(0).get("city"));

		// Check specific pet
		List<Map<String, Object>> pets = jdbcTemplate
			.queryForList("SELECT name, type_id, owner_id FROM pets WHERE id = 1");
		assertEquals(1, pets.size());
		assertEquals("Leo", pets.get(0).get("name"));
		assertEquals(1, pets.get(0).get("type_id"));
		assertEquals(1, pets.get(0).get("owner_id"));
	}

	@Test
	public void testIdempotency() throws IOException {
		// Test that running the migration script multiple times doesn't cause errors
		Path migrationFile = Paths.get("src/main/resources/db/migration/V2__Initial_Data.sql");
		String migrationScript = Files.readString(migrationFile);

		// Get initial counts
		Integer initialVetCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM vets", Integer.class);
		Integer initialOwnerCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM owners", Integer.class);

		// Execute migration script again (should not fail or duplicate data)
		try {
			String[] statements = migrationScript.split(";");
			for (String statement : statements) {
				statement = statement.trim();
				if (!statement.isEmpty() && !statement.startsWith("--")) {
					jdbcTemplate.execute(statement);
				}
			}
		}
		catch (Exception e) {
			fail("Migration script should be idempotent and not fail on re-execution: " + e.getMessage());
		}

		// Verify counts remain the same (no duplicates)
		Integer finalVetCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM vets", Integer.class);
		Integer finalOwnerCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM owners", Integer.class);

		assertEquals(initialVetCount, finalVetCount, "Vet count should remain same after re-running migration");
		assertEquals(initialOwnerCount, finalOwnerCount, "Owner count should remain same after re-running migration");
	}

}