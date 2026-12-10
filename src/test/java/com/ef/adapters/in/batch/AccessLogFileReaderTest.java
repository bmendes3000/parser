package com.ef.adapters.in.batch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.batch.infrastructure.item.ExecutionContext;

class AccessLogFileReaderTest {

	@TempDir
	Path tempDir;

	@Test
	void readsEveryLineUntilEndOfFile() throws Exception {
		Path log = tempDir.resolve("access.log");
		Files.write(log, List.of(
				"2017-01-01 13:00:00.000|192.168.1.10|GET|200|/home",
				"2017-01-01 13:10:00.000|192.168.1.10|GET|200|/about"));

		AccessLogFileReader reader = new AccessLogFileReader(log.toString());
		reader.open(new ExecutionContext());

		assertEquals("2017-01-01 13:00:00.000|192.168.1.10|GET|200|/home", reader.read());
		assertEquals("2017-01-01 13:10:00.000|192.168.1.10|GET|200|/about", reader.read());
		assertNull(reader.read());

		reader.close();
	}

	@Test
	void emptyLineEndsTheStep() throws Exception {
		Path log = tempDir.resolve("access.log");
		Files.write(log, List.of(
				"2017-01-01 13:00:00.000|192.168.1.10|GET|200|/home",
				"",
				"2017-01-01 13:10:00.000|192.168.1.10|GET|200|/about"));

		AccessLogFileReader reader = new AccessLogFileReader(log.toString());
		reader.open(new ExecutionContext());

		assertEquals("2017-01-01 13:00:00.000|192.168.1.10|GET|200|/home", reader.read());
		// As in the original reader, an empty line ends the step.
		assertNull(reader.read());

		reader.close();
	}

}
