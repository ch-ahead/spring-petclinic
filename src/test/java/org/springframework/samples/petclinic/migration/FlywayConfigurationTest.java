package org.springframework.samples.petclinic.migration;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test to verify Flyway configuration properties are correctly set.
 */
@SpringBootTest
@TestPropertySource(locations = "classpath:application.properties")
public class FlywayConfigurationTest {

	@Autowired
	private Environment environment;

	@Test
	public void shouldHaveFlywayEnabled() {
		String flywayEnabled = environment.getProperty("spring.flyway.enabled");
		assertThat(flywayEnabled).isEqualTo("true");
	}

	@Test
	public void shouldHaveBaselineOnMigrateEnabled() {
		String baselineOnMigrate = environment.getProperty("spring.flyway.baseline-on-migrate");
		assertThat(baselineOnMigrate).isEqualTo("true");
	}

	@Test
	public void shouldHaveCorrectMigrationLocation() {
		String locations = environment.getProperty("spring.flyway.locations");
		assertThat(locations).isEqualTo("classpath:db/migration");
	}

	@Test
	public void shouldValidateMigrationChecksums() {
		String validateOnMigrate = environment.getProperty("spring.flyway.validate-on-migrate");
		assertThat(validateOnMigrate).isEqualTo("true");
	}

	@Test
	public void shouldHaveBaselineVersion() {
		String baselineVersion = environment.getProperty("spring.flyway.baseline-version");
		assertThat(baselineVersion).isEqualTo("0");
	}

	@Test
	public void shouldHaveBaselineDescription() {
		String baselineDescription = environment.getProperty("spring.flyway.baseline-description");
		assertThat(baselineDescription).isEqualTo("Initial baseline");
	}

}