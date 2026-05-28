package org.springframework.samples.petclinic.security;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test to verify that secret management documentation and setup scripts exist.
 */
class SecretManagementDocumentationTest {

	@Test
	void testSecretManagementDocumentationExists() {
		Path docPath = Paths.get("docs/SECRET_MANAGEMENT.md");
		assertTrue(Files.exists(docPath), "Secret management documentation should exist at docs/SECRET_MANAGEMENT.md");
	}

	@Test
	void testSecretManagementDocumentationContainsRequiredSections() throws IOException {
		Path docPath = Paths.get("docs/SECRET_MANAGEMENT.md");
		String content = new String(Files.readAllBytes(docPath));

		// Verify key sections exist
		assertTrue(content.contains("Prerequisites"), "Documentation should contain Prerequisites section");
		assertTrue(content.contains("Setup Steps"), "Documentation should contain Setup Steps section");
		assertTrue(content.contains("Google Cloud Service Account"),
				"Documentation should contain Google Cloud Service Account setup");
		assertTrue(content.contains("Workload Identity"),
				"Documentation should contain Workload Identity configuration");
		assertTrue(content.contains("External Secrets Operator"),
				"Documentation should contain External Secrets Operator setup");
		assertTrue(content.contains("Security Best Practices"),
				"Documentation should contain Security Best Practices section");
	}

	@Test
	void testSetupScriptExists() {
		Path scriptPath = Paths.get("scripts/setup-secrets.sh");
		assertTrue(Files.exists(scriptPath), "Setup script should exist at scripts/setup-secrets.sh");
		assertTrue(Files.isExecutable(scriptPath), "Setup script should be executable");
	}

	@Test
	void testSetupScriptContainsRequiredCommands() throws IOException {
		Path scriptPath = Paths.get("scripts/setup-secrets.sh");
		String content = new String(Files.readAllBytes(scriptPath));

		// Verify key commands exist
		assertTrue(content.contains("gcloud iam service-accounts create"),
				"Setup script should create Google Service Account");
		assertTrue(content.contains("gcloud secrets create"), "Setup script should create secrets in Secret Manager");
		assertTrue(content.contains("secretmanager.googleapis.com"), "Setup script should enable Secret Manager API");
		assertTrue(content.contains("openssl rand"), "Setup script should generate secure passwords");
	}

	@Test
	void testExampleSecretsDirectoryExists() {
		Path secretsPath = Paths.get("secrets");
		assertTrue(Files.exists(secretsPath), "Secrets directory should exist for local development");
		assertTrue(Files.isDirectory(secretsPath), "Secrets path should be a directory");
	}

}