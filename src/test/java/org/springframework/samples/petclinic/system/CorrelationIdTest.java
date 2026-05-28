package org.springframework.samples.petclinic.system;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class CorrelationIdTest {

	private ListAppender<ILoggingEvent> listAppender;

	private Logger logger;

	@BeforeEach
	void setUp() {
		logger = (Logger) LoggerFactory.getLogger(CorrelationIdTest.class);
		listAppender = new ListAppender<>();
		listAppender.start();
		logger.addAppender(listAppender);
		MDC.clear();
	}

	@Test
	void shouldGenerateCorrelationId() {
		// Given
		String correlationId = "test-correlation-id-123";

		// When
		MDC.put("correlationId", correlationId);
		logger.info("Test message with correlation ID");

		// Then
		assertEquals(1, listAppender.list.size());
		ILoggingEvent loggingEvent = listAppender.list.get(0);
		assertEquals(correlationId, loggingEvent.getMDCPropertyMap().get("correlationId"));
	}

	@Test
	void shouldHandleMissingCorrelationId() {
		// When
		logger.info("Test message without correlation ID");

		// Then
		assertEquals(1, listAppender.list.size());
		ILoggingEvent loggingEvent = listAppender.list.get(0);
		assertNull(loggingEvent.getMDCPropertyMap().get("correlationId"));
	}

}