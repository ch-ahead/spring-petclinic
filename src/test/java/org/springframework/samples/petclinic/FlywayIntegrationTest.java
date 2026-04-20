/*
 * Copyright 2012-2025 the original author or authors.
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

package org.springframework.samples.petclinic;

import static org.assertj.core.api.Assertions.assertThat;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

/**
 * Test to verify Flyway dependency and auto-configuration.
 */
@SpringBootTest
public class FlywayIntegrationTest {

	@Autowired
	private ApplicationContext applicationContext;

	@Test
	void flywayBeanIsPresent() {
		// Verify that Flyway bean is auto-configured and available in the Spring context
		assertThat(applicationContext.containsBean("flyway")).isTrue();

		// Verify we can get the Flyway bean
		Flyway flyway = applicationContext.getBean(Flyway.class);
		assertThat(flyway).isNotNull();
	}

	@Test
	void flywayClassIsOnClasspath() {
		// Verify that Flyway core classes are available on the classpath
		try {
			Class.forName("org.flywaydb.core.Flyway");
			Class.forName("org.flywaydb.core.api.migration.JavaMigration");
		}
		catch (ClassNotFoundException e) {
			throw new AssertionError("Flyway classes should be available on classpath", e);
		}
	}

}