package com.ef.domain.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.NoSuchElementException;

import org.junit.jupiter.api.Test;

import com.ef.domain.model.AccessDetailLog;

class AccessDetailLogFormatTest {

	@Test
	void parsesAValidLine() {
		AccessDetailLog detail = AccessDetailLogFormat.parse(
				"2017-01-01 13:00:00.000|192.168.1.10|GET|200|/home");

		assertEquals(LocalDateTime.of(2017, 1, 1, 13, 0, 0), detail.getDtAccess());
		assertEquals("192.168.1.10", detail.getAddressIp());
		assertEquals("GET", detail.getMethodHttp());
		assertEquals("200", detail.getReturnCode());
		assertEquals("/home", detail.getLocalAccess());
	}

	@Test
	void rejectsALineWithAnInvalidDate() {
		assertThrows(DateTimeParseException.class, () -> AccessDetailLogFormat.parse(
				"01/01/2017 13:00:00|192.168.1.10|GET|200|/home"));
	}

	@Test
	void rejectsALineWithMissingFields() {
		assertThrows(NoSuchElementException.class, () -> AccessDetailLogFormat.parse(
				"2017-01-01 13:00:00.000|192.168.1.10|GET"));
	}

}
