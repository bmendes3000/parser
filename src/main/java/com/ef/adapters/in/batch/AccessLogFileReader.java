package com.ef.adapters.in.batch;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.batch.infrastructure.item.ItemStreamReader;

/**
 * Reads the access log file line by line.
 *
 * <p>Behaviour preserved from the original {@code ItemReaderParser}:</p>
 * <ul>
 *   <li>the first line is loaded when the step opens;</li>
 *   <li>{@link #read()} returns the current line and advances to the next;</li>
 *   <li>a {@code null} or empty line ends the step;</li>
 *   <li>the file is closed when the step closes.</li>
 * </ul>
 */
public class AccessLogFileReader implements ItemStreamReader<String> {

	private static final Logger log = LoggerFactory.getLogger(AccessLogFileReader.class);

	private final String accessLog;

	private BufferedReader buffer;

	private String line;

	public AccessLogFileReader(final String accessLog) {
		this.accessLog = accessLog;
	}

	@Override
	public void open(final ExecutionContext executionContext) {
		try {
			log.debug("Preparing to read log file");
			buffer = Files.newBufferedReader(Path.of(accessLog));
			line = buffer.readLine();
			log.debug("Reader ready for reading log file");
		} catch (IOException e) {
			throw new UncheckedIOException("Could not open access log file: " + accessLog, e);
		}
	}

	@Override
	public String read() throws Exception {
		log.debug("Checking the selected line");
		if (line != null && !line.isEmpty()) {
			String current = line;
			line = buffer.readLine();
			return current;
		}
		return null;
	}

	@Override
	public void update(final ExecutionContext executionContext) {
		// No restart state: the file is always read from the beginning.
	}

	@Override
	public void close() {
		log.debug("Closing the buffer to allow access to the log file");
		if (buffer != null) {
			try {
				buffer.close();
			} catch (IOException e) {
				throw new UncheckedIOException("Could not close access log file: " + accessLog, e);
			}
		}
	}

}
