package org.springframework.samples.petclinic.migration;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Simple test to verify migration file existence and basic content.
 */
public class SimpleMigrationTest {

	@Test
	public void testMigrationFileExists() {
		// Verify V2__Initial_Data.sql file exists in db/migration directory
		Path migrationFile = Paths.get("src/main/resources/db/migration/V2__Initial_Data.sql");
		assertTrue(Files.exists(migrationFile), "V2__Initial_Data.sql file should exist in db/migration directory");
	}

	@Test
	public void testMigrationScriptUsesIdempotentStatements() throws IOException {
		// Read the migration file content
		Path migrationFile = Paths.get("src/main/resources/db/migration/V2__Initial_Data.sql");
		String content = Files.readString(migrationFile);

		// Verify script uses MERGE statements for idempotency (H2 equivalent of INSERT
		// IGNORE)
		assertTrue(content.contains("MERGE INTO"), "Migration script should use MERGE statements for idempotency");

		// Verify it handles duplicate key conflicts gracefully with KEY() clause
		assertTrue(content.contains("KEY("), "Migration script should use KEY() clause to handle duplicate conflicts");
	}

	@Test
	public void testAllTablesIncluded() throws IOException {
		// Read the migration file content
		Path migrationFile = Paths.get("src/main/resources/db/migration/V2__Initial_Data.sql");
		String content = Files.readString(migrationFile);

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
	public void testDataCountsMatchOriginal() throws IOException {
		// Read both files and compare data counts
		Path originalFile = Paths.get("src/main/resources/db/h2/data.sql");
		Path migrationFile = Paths.get("src/main/resources/db/migration/V2__Initial_Data.sql");

		String originalContent = Files.readString(originalFile);
		String migrationContent = Files.readString(migrationFile);

		// Count INSERT statements in original vs MERGE statements in migration
		int originalVetInserts = countOccurrences(originalContent, "INSERT INTO vets");
		int migrationVetMerges = countOccurrences(migrationContent, "MERGE INTO vets");
		assertEquals(originalVetInserts, migrationVetMerges, "Vet count should match between original and migration");

		int originalOwnerInserts = countOccurrences(originalContent, "INSERT INTO owners");
		int migrationOwnerMerges = countOccurrences(migrationContent, "MERGE INTO owners");
		assertEquals(originalOwnerInserts, migrationOwnerMerges,
				"Owner count should match between original and migration");

		int originalPetInserts = countOccurrences(originalContent, "INSERT INTO pets");
		int migrationPetMerges = countOccurrences(migrationContent, "MERGE INTO pets");
		assertEquals(originalPetInserts, migrationPetMerges, "Pet count should match between original and migration");

		int originalVisitInserts = countOccurrences(originalContent, "INSERT INTO visits");
		int migrationVisitMerges = countOccurrences(migrationContent, "MERGE INTO visits");
		assertEquals(originalVisitInserts, migrationVisitMerges,
				"Visit count should match between original and migration");
	}

	private int countOccurrences(String text, String pattern) {
		int count = 0;
		int index = 0;
		while ((index = text.indexOf(pattern, index)) != -1) {
			count++;
			index += pattern.length();
		}
		return count;
	}

}