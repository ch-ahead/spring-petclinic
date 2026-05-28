package org.springframework.samples.petclinic.security;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.util.FileCopyUtils;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Security test to ensure no hardcoded credentials exist in configuration files.
 */
class HardcodedCredentialsTest {

	@Test
	void testNoHardcodedCredentialsInPostgresProperties() throws IOException {
		ClassPathResource resource = new ClassPathResource("application-postgres.properties");
		String content = FileCopyUtils
			.copyToString(new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8));

		// Verify no hardcoded 'petclinic' credentials
		assertFalse(content.contains("petclinic}"),
				"Postgres properties should not contain hardcoded 'petclinic' credentials");

		// Verify environment variable placeholders are used with empty defaults
		assertTrue(content.contains("${POSTGRES_USER:}") && content.contains("${POSTGRES_PASS:}"),
				"Postgres properties should use environment variable placeholders with empty defaults");
	}

	@Test
	void testNoHardcodedCredentialsInMysqlProperties() throws IOException {
		ClassPathResource resource = new ClassPathResource("application-mysql.properties");
		String content = FileCopyUtils
			.copyToString(new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8));

		// Verify no hardcoded 'petclinic' credentials
		assertFalse(content.contains("petclinic}"),
				"MySQL properties should not contain hardcoded 'petclinic' credentials");

		// Verify environment variable placeholders are used with empty defaults
		assertTrue(content.contains("${MYSQL_USER:}") && content.contains("${MYSQL_PASS:}"),
				"MySQL properties should use environment variable placeholders with empty defaults");
	}

	@Test
	void testNoHardcodedCredentialsInKubernetesConfig() throws IOException {
		String content = new String(Files.readAllBytes(Paths.get("k8s/db.yml")), StandardCharsets.UTF_8);

		// Verify no hardcoded 'user'/'pass' credentials
		assertFalse(content.contains("username: \"user\"") || content.contains("password: \"pass\""),
				"Kubernetes config should not contain hardcoded 'user'/'pass' credentials");

		// Verify external secrets or secret manager references are used
		assertTrue(
				content.contains("external-secrets.io") || content.contains("ExternalSecret")
						|| content.contains("SecretStore"),
				"Kubernetes config should use External Secrets Operator for secret management");

		// Verify workload identity is configured
		assertTrue(content.contains("workloadIdentity") || content.contains("iam.gke.io/gcp-service-account"),
				"Kubernetes config should have Workload Identity configured");
	}

	@Test
	void testNoHardcodedCredentialsInDockerCompose() throws IOException {
		String content = new String(Files.readAllBytes(Paths.get("docker-compose.yml")), StandardCharsets.UTF_8);

		// Verify no hardcoded 'petclinic' credentials
		assertFalse(content.contains("MYSQL_PASSWORD=petclinic") || content.contains("POSTGRES_PASSWORD=petclinic"),
				"Docker Compose should not contain hardcoded 'petclinic' credentials");

		// Verify environment variable references or secrets are used
		assertTrue(content.contains("${") || content.contains("secrets:") || content.contains("_FILE"),
				"Docker Compose should use environment variables or Docker secrets");

		// Verify secrets section exists
		assertTrue(content.contains("secrets:"), "Docker Compose should define a secrets section");
	}

	@Test
	void testSecretsDirectoryIsGitIgnored() throws IOException {
		String gitignoreContent = new String(Files.readAllBytes(Paths.get(".gitignore")), StandardCharsets.UTF_8);

		// Verify secrets directory is in .gitignore
		assertTrue(gitignoreContent.contains("secrets/"),
				"Secrets directory should be in .gitignore to prevent committing sensitive files");
	}

}