package org.springframework.samples.petclinic.docker;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests to validate Dockerfile configuration meets security and best practices
 * requirements
 */
class DockerfileValidationTest {

	@Test
	void dockerfileShouldExist() {
		Path dockerfilePath = Paths.get("Dockerfile");
		assertTrue(Files.exists(dockerfilePath), "Dockerfile should exist in project root");
	}

	@Test
	void dockerfileShouldUseOpenJdk17JreSlimBaseImage() throws IOException {
		Path dockerfilePath = Paths.get("Dockerfile");
		String content = Files.readString(dockerfilePath);

		assertTrue(content.contains("openjdk:17-jre-slim"), "Dockerfile should use openjdk:17-jre-slim as base image");
	}

	@Test
	void dockerfileShouldUseMultiStageBuilds() throws IOException {
		Path dockerfilePath = Paths.get("Dockerfile");
		String content = Files.readString(dockerfilePath);

		// Should have at least two FROM statements for multi-stage build
		long fromCount = content.lines().filter(line -> line.trim().toUpperCase().startsWith("FROM")).count();

		assertTrue(fromCount >= 2, "Dockerfile should use multi-stage builds (multiple FROM statements)");
	}

	@Test
	void dockerfileShouldCreateNonRootUser() throws IOException {
		Path dockerfilePath = Paths.get("Dockerfile");
		String content = Files.readString(dockerfilePath);

		assertTrue(content.contains("RUN addgroup") || content.contains("RUN groupadd")
				|| content.contains("RUN useradd") || content.contains("RUN adduser"),
				"Dockerfile should create a non-root user");

		assertTrue(content.contains("USER ") && !content.contains("USER root"),
				"Dockerfile should switch to non-root user");
	}

	@Test
	void dockerfileShouldExposePort8080() throws IOException {
		Path dockerfilePath = Paths.get("Dockerfile");
		String content = Files.readString(dockerfilePath);

		assertTrue(content.contains("EXPOSE 8080"), "Dockerfile should expose port 8080");
	}

	@Test
	void dockerfileShouldHaveHealthcheck() throws IOException {
		Path dockerfilePath = Paths.get("Dockerfile");
		String content = Files.readString(dockerfilePath);

		assertTrue(content.contains("HEALTHCHECK"), "Dockerfile should include a healthcheck");
	}

}