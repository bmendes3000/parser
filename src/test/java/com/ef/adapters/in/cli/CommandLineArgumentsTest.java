package com.ef.adapters.in.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.ef.domain.model.ParserArguments;
import com.ef.domain.model.TypeDuration;

class CommandLineArgumentsTest {

	@TempDir
	Path tempDir;

	private String[] args(final String logPath) {
		return new String[] {
				"--accesslog=" + logPath,
				"--startDate=2017-01-01.13:00:00",
				"--duration=hourly",
				"--threshold=100"
		};
	}

	@Test
	void parsesValidArguments() throws IOException {
		Path log = Files.createFile(tempDir.resolve("access.log"));

		ParserArguments parsed = CommandLineArguments.parse(args(log.toString()));

		assertEquals(log.toString(), parsed.accessLog());
		assertEquals(LocalDateTime.of(2017, 1, 1, 13, 0, 0), parsed.startDate());
		assertEquals(TypeDuration.Hourly, parsed.duration());
		assertEquals(100, parsed.threshold());
	}

	@Test
	void rejectsFewerThanFourArguments() {
		InvalidArgumentsException error = assertThrows(InvalidArgumentsException.class,
				() -> CommandLineArguments.parse(new String[] { "--accesslog=/tmp/x" }));

		assertTrue(error.getErrors().contains("Please! send everything arguments to program execution"));
	}

	@Test
	void rejectsMissingAccessLog() {
		InvalidArgumentsException error = assertThrows(InvalidArgumentsException.class,
				() -> CommandLineArguments.parse(new String[] {
						"--startDate=2017-01-01.13:00:00", "--duration=hourly", "--threshold=100",
						"--extra=ignored" }));

		assertTrue(error.getErrors().contains("Send path to access log"));
	}

	@Test
	void rejectsNonexistentLogFile() {
		InvalidArgumentsException error = assertThrows(InvalidArgumentsException.class,
				() -> CommandLineArguments.parse(args("/tmp/does-not-exist-access.log")));

		assertTrue(error.getErrors().contains("File Not Found."));
	}

	@Test
	void rejectsDateInTheWrongFormat() throws IOException {
		Path log = Files.createFile(tempDir.resolve("access.log"));
		String[] bad = args(log.toString());
		bad[1] = "--startDate=2017-01-01 13:00:00";

		InvalidArgumentsException error = assertThrows(InvalidArgumentsException.class,
				() -> CommandLineArguments.parse(bad));

		assertTrue(error.getErrors().contains("Error on convert the date value"));
	}

	@Test
	void rejectsImpossibleDate() throws IOException {
		Path log = Files.createFile(tempDir.resolve("access.log"));
		String[] bad = args(log.toString());
		bad[1] = "--startDate=2017-02-30.13:00:00";

		InvalidArgumentsException error = assertThrows(InvalidArgumentsException.class,
				() -> CommandLineArguments.parse(bad));

		assertTrue(error.getErrors().contains("The format date isn't valid"));
	}

	@Test
	void rejectsUnknownDuration() throws IOException {
		Path log = Files.createFile(tempDir.resolve("access.log"));
		String[] bad = args(log.toString());
		bad[2] = "--duration=weekly";

		InvalidArgumentsException error = assertThrows(InvalidArgumentsException.class,
				() -> CommandLineArguments.parse(bad));

		assertTrue(error.getErrors().contains("The value sent in the duration parameter isn't correct"));
	}

	@Test
	void rejectsNegativeThreshold() throws IOException {
		Path log = Files.createFile(tempDir.resolve("access.log"));
		String[] bad = args(log.toString());
		bad[3] = "--threshold=-1";

		InvalidArgumentsException error = assertThrows(InvalidArgumentsException.class,
				() -> CommandLineArguments.parse(bad));

		assertTrue(error.getErrors().contains("The value sent in the threshold parameter isn't correct"));
	}

	@Test
	void rejectsNonNumericThreshold() throws IOException {
		Path log = Files.createFile(tempDir.resolve("access.log"));
		String[] bad = args(log.toString());
		bad[3] = "--threshold=many";

		InvalidArgumentsException error = assertThrows(InvalidArgumentsException.class,
				() -> CommandLineArguments.parse(bad));

		assertTrue(error.getErrors().contains("The value sent in the threshold parameter isn't correct"));
	}

	@Test
	void collectsSeveralErrorsAtOnce() {
		InvalidArgumentsException error = assertThrows(InvalidArgumentsException.class,
				() -> CommandLineArguments.parse(new String[] {
						"--accesslog=/tmp/does-not-exist-access.log",
						"--startDate=nope",
						"--duration=weekly",
						"--threshold=many" }));

		assertEquals(4, error.getErrors().size());
	}

}
