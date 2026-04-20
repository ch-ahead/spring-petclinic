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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test to verify Flyway configuration is properly set up.
 *
 * @author Spring PetClinic Team
 */
@SpringBootTest
@ActiveProfiles("h2-flyway")
class FlywayConfigurationTest {

	@Autowired
	private ApplicationContext applicationContext;

	@Test
	void flywayBeanIsConfigured() {
		// Verify that Flyway bean is properly configured and available
		assertThat(applicationContext.containsBean("flyway")).isTrue();

		Flyway flyway = applicationContext.getBean(Flyway.class);
		assertThat(flyway).isNotNull();

		// Verify Flyway configuration
		var configuration = flyway.getConfiguration();
		assertThat(configuration.getLocations()).isNotEmpty();
		assertThat(configuration.getLocations()[0].getPath()).contains("migration");
	}

	@Test
	void flywayMigrationLocationIsCorrect() {
		Flyway flyway = applicationContext.getBean(Flyway.class);
		var configuration = flyway.getConfiguration();

		// Verify that migration location is set to classpath:db/migration
		boolean hasCorrectLocation = false;
		for (var location : configuration.getLocations()) {
			if (location.getPath().contains("db/migration")) {
				hasCorrectLocation = true;
				break;
			}
		}
		assertThat(hasCorrectLocation).isTrue();
	}

}