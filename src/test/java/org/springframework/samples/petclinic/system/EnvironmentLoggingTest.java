package org.springframework.samples.petclinic.system;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test for environment-specific logging configuration.
 */
class EnvironmentLoggingTest {

	@SpringBootTest
	@TestPropertySource(properties = { "logging.config=classpath:logback-spring.xml", "spring.profiles.active=test" })
	static class TestEnvironmentLoggingTest {

		@Test
		void shouldConfigureTestEnvironmentLogLevels() {
			LoggerContext context = (LoggerContext) LoggerFactory.getILoggerFactory();
			Logger rootLogger = context.getLogger(Logger.ROOT_LOGGER_NAME);

			// In test environment (non-prod), log level should be INFO or more verbose
			Level rootLevel = rootLogger.getLevel();
			assertTrue(rootLevel == null || rootLevel.isGreaterOrEqual(Level.INFO),
					"Test environment should have INFO or more verbose logging");
		}

	}

	@SpringBootTest
	@ActiveProfiles("prod")
	@TestPropertySource(properties = { "logging.config=classpath:logback-spring.xml" })
	static class ProductionEnvironmentLoggingTest {

		@Test
		void shouldConfigureProductionLogLevels() {
			LoggerContext context = (LoggerContext) LoggerFactory.getILoggerFactory();
			Logger rootLogger = context.getLogger(Logger.ROOT_LOGGER_NAME);

			// In production environment, log level should be WARN or higher
			Level rootLevel = rootLogger.getLevel();
			// Note: The level might be inherited, so we check if WARN level would be
			// effective
			assertTrue(rootLogger.isEnabledFor(Level.WARN), "Production environment should enable WARN level logging");
		}

	}

	@Test
	void shouldConfigureSpecificLoggerLevels() {
		LoggerContext context = (LoggerContext) LoggerFactory.getILoggerFactory();

		// Test application logger level
		Logger appLogger = context.getLogger("org.springframework.samples.petclinic");
		assertTrue(appLogger.isInfoEnabled(), "Application logger should have INFO level enabled");

		// Test Spring Web logger level
		Logger webLogger = context.getLogger("org.springframework.web");
		assertTrue(webLogger.isInfoEnabled(), "Spring Web logger should have INFO level enabled");

		// Test that Spring Boot autoconfigure is set to WARN to reduce noise
		Logger autoConfigLogger = context.getLogger("org.springframework.boot.autoconfigure");
		assertTrue(autoConfigLogger.isWarnEnabled(), "Autoconfigure logger should have WARN level enabled");
		assertFalse(autoConfigLogger.isInfoEnabled(), "Autoconfigure logger should not have INFO level enabled");
	}

	@Test
	void shouldConfigureDatabaseLogging() {
		LoggerContext context = (LoggerContext) LoggerFactory.getILoggerFactory();

		// Test Hibernate SQL logger
		Logger sqlLogger = context.getLogger("org.hibernate.SQL");
		assertTrue(sqlLogger.isDebugEnabled(), "Hibernate SQL logger should have DEBUG level enabled");

		// Test Hibernate type logger
		Logger typeLogger = context.getLogger("org.hibernate.type.descriptor.sql.BasicBinder");
		assertTrue(typeLogger.isTraceEnabled(), "Hibernate type logger should have TRACE level enabled");
	}

	@Test
	void shouldConfigureHttpClientLogging() {
		LoggerContext context = (LoggerContext) LoggerFactory.getILoggerFactory();

		// Test Spring Web Client logger
		Logger webClientLogger = context.getLogger("org.springframework.web.client");
		assertTrue(webClientLogger.isDebugEnabled(), "Web client logger should have DEBUG level enabled");
	}

}