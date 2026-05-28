package org.springframework.samples.petclinic.system;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@TestPropertySource(properties = { "logging.config=classpath:logback-spring.xml" })
class LoggingConfigurationTest {

	@Test
	void contextLoads() {
		// This test ensures that the Spring context loads successfully with our logging
		// configuration
		assertNotNull("Context should load successfully");
	}

}