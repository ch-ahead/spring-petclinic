/*
 * Copyright 2012-2019 the original author or authors.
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

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verification test for MySQL migration implementation. This test verifies that all the
 * necessary components are in place for MySQL migration without requiring Docker or
 * actual database connections.
 */
class MySQLMigrationVerificationTest {

	@Test
	void verifyMySQLConfigurationFileExists() throws IOException {
		Resource resource = new ClassPathResource("application-mysql.properties");
		assertThat(resource.exists()).as("MySQL configuration file should exist").isTrue();

		Properties props = new Properties();
		props.load(resource.getInputStream());

		// Verify key MySQL configuration properties
		assertThat(props.getProperty("database")).isEqualTo("mysql");
		assertThat(props.getProperty("spring.datasource.url")).contains("mysql");
		assertThat(props.getProperty("spring.flyway.enabled")).isEqualTo("true");
		assertThat(props.getProperty("spring.sql.init.mode")).isEqualTo("never");
	}

	@Test
	void verifyFlywayMigrationFilesExist() {
		Resource schemaResource = new ClassPathResource("db/migration/V1__Create_schema.sql");
		assertThat(schemaResource.exists()).as("Schema migration file should exist").isTrue();

		Resource dataResource = new ClassPathResource("db/migration/V2__Insert_initial_data.sql");
		assertThat(dataResource.exists()).as("Data migration file should exist").isTrue();
	}

	@Test
	void verifyMigrationFilesContainMySQLSyntax() throws IOException {
		Resource schemaResource = new ClassPathResource("db/migration/V1__Create_schema.sql");
		String schemaContent = Files.readString(Paths.get(schemaResource.getURI()));

		// Verify MySQL-specific syntax
		assertThat(schemaContent).contains("engine=InnoDB");
		assertThat(schemaContent).contains("AUTO_INCREMENT");
		assertThat(schemaContent).contains("INT(4) UNSIGNED");

		Resource dataResource = new ClassPathResource("db/migration/V2__Insert_initial_data.sql");
		String dataContent = Files.readString(Paths.get(dataResource.getURI()));

		// Verify MySQL-specific INSERT syntax
		assertThat(dataContent).contains("INSERT IGNORE INTO");
	}

	@Test
	void verifyPomXmlContainsMySQLDependencies() throws IOException {
		Path pomPath = Paths.get("pom.xml");
		String pomContent = Files.readString(pomPath);

		// Verify MySQL connector dependency
		assertThat(pomContent).contains("mysql-connector-j");

		// Verify Flyway MySQL dependency
		assertThat(pomContent).contains("flyway-mysql");

		// Verify Flyway core dependency
		assertThat(pomContent).contains("flyway-core");
	}

	@Test
	void verifyDockerComposeContainsMySQLService() throws IOException {
		Path dockerComposePath = Paths.get("docker-compose.yml");
		String dockerComposeContent = Files.readString(dockerComposePath);

		// Verify MySQL service configuration
		assertThat(dockerComposeContent).contains("mysql:");
		assertThat(dockerComposeContent).contains("image: mysql:");
		assertThat(dockerComposeContent).contains("MYSQL_USER=petclinic");
		assertThat(dockerComposeContent).contains("MYSQL_PASSWORD=petclinic");
		assertThat(dockerComposeContent).contains("MYSQL_DATABASE=petclinic");
	}

	@Test
	void verifyMySQLConfigurationProperties() throws IOException {
		Resource resource = new ClassPathResource("application-mysql.properties");
		Properties props = new Properties();
		props.load(resource.getInputStream());

		// Verify datasource configuration
		assertThat(props.getProperty("spring.datasource.url"))
			.as("MySQL URL should be configurable via environment variable")
			.contains("${MYSQL_URL:jdbc:mysql://localhost/petclinic}");

		assertThat(props.getProperty("spring.datasource.username"))
			.as("MySQL username should be configurable via environment variable")
			.contains("${MYSQL_USER:petclinic}");

		assertThat(props.getProperty("spring.datasource.password"))
			.as("MySQL password should be configurable via environment variable")
			.contains("${MYSQL_PASS:petclinic}");

		// Verify Flyway configuration
		assertThat(props.getProperty("spring.flyway.locations")).as("Flyway should use migration directory")
			.isEqualTo("classpath:db/migration");

		assertThat(props.getProperty("spring.flyway.baseline-on-migrate")).as("Flyway should baseline on migrate")
			.isEqualTo("true");

		assertThat(props.getProperty("spring.flyway.baseline-version")).as("Flyway baseline version should be 0")
			.isEqualTo("0");
	}

	@Test
	void verifyMigrationFileNamingConvention() {
		// Verify migration files follow Flyway naming convention
		Resource v1Resource = new ClassPathResource("db/migration/V1__Create_schema.sql");
		assertThat(v1Resource.exists()).as("V1 migration should exist").isTrue();

		Resource v2Resource = new ClassPathResource("db/migration/V2__Insert_initial_data.sql");
		assertThat(v2Resource.exists()).as("V2 migration should exist").isTrue();

		// Verify no conflicting migration files exist
		Resource conflictResource = new ClassPathResource("db/migration/V1_1__Conflict.sql");
		assertThat(conflictResource.exists()).as("No conflicting migration files should exist").isFalse();
	}

	@Test
	void verifyMySQLTestConfigurationExists() {
		// Verify test configuration for MySQL exists
		Resource testResource = new ClassPathResource(
				"org/springframework/samples/petclinic/migration/FlywayMySQLMigrationTest.class");
		// Note: This checks if the test class was compiled, indicating it exists
		assertThat(testResource.exists()
				|| new ClassPathResource("org/springframework/samples/petclinic/migration/MySQLConfigurationTest.class")
					.exists())
			.as("MySQL test configuration should exist")
			.isTrue();
	}

}