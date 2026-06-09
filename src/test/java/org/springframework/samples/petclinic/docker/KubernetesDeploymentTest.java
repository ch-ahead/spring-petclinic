package org.springframework.samples.petclinic.docker;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests to validate Kubernetes deployment uses custom container image
 */
class KubernetesDeploymentTest {

	@Test
	void deploymentShouldUseCustomContainerImage() throws IOException {
		Path deploymentPath = Paths.get("k8s/petclinic.yml");
		String content = Files.readString(deploymentPath);

		assertFalse(content.contains("dsyer/petclinic"), "Deployment should not use hardcoded external image");

		assertTrue(content.contains("gcr.io") || content.contains("${IMAGE}") || content.contains("IMAGE_TAG"),
				"Deployment should use configurable custom image reference");
	}

	@Test
	void deploymentShouldHaveSecurityContext() throws IOException {
		Path deploymentPath = Paths.get("k8s/petclinic.yml");
		String content = Files.readString(deploymentPath);

		assertTrue(content.contains("securityContext"), "Deployment should include security context");

		assertTrue(content.contains("runAsNonRoot: true") || content.contains("runAsUser:"),
				"Deployment should run as non-root user");
	}

}