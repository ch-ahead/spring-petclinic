package org.springframework.samples.petclinic.docker;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests to validate GitHub Actions workflow includes container registry integration
 */
class GitHubActionsWorkflowTest {

	@Test
	void workflowShouldIncludeDockerBuildStep() throws IOException {
		Path workflowPath = Paths.get(".github/workflows/maven-build.yml");
		String content = Files.readString(workflowPath);

		assertTrue(content.contains("docker") || content.contains("Docker"),
				"Workflow should include Docker build steps");
	}

	@Test
	void workflowShouldIncludeGoogleContainerRegistryAuth() throws IOException {
		Path workflowPath = Paths.get(".github/workflows/maven-build.yml");
		String content = Files.readString(workflowPath);

		assertTrue(content.contains("gcr.io") || content.contains("google-github-actions/auth"),
				"Workflow should include Google Container Registry authentication");
	}

	@Test
	void workflowShouldTagImagesWithCommitSha() throws IOException {
		Path workflowPath = Paths.get(".github/workflows/maven-build.yml");
		String content = Files.readString(workflowPath);

		assertTrue(content.contains("${{ github.sha }}") || content.contains("${GITHUB_SHA}"),
				"Workflow should tag images with git commit SHA");
	}

	@Test
	void workflowShouldIncludeTrivySecurityScanning() throws IOException {
		Path workflowPath = Paths.get(".github/workflows/maven-build.yml");
		String content = Files.readString(workflowPath);

		assertTrue(content.contains("trivy") || content.contains("Trivy"),
				"Workflow should include Trivy security scanning");
	}

	@Test
	void workflowShouldPushToContainerRegistry() throws IOException {
		Path workflowPath = Paths.get(".github/workflows/maven-build.yml");
		String content = Files.readString(workflowPath);

		assertTrue(content.contains("docker push") || content.contains("docker/build-push-action"),
				"Workflow should push images to container registry");
	}

}