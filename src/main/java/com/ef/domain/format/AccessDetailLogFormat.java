package com.ef.domain.format;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.StringTokenizer;

import com.ef.domain.model.AccessDetailLog;

/**
 * Parses one access log line into an {@link AccessDetailLog}.
 *
 * <p>Line format (fields separated by {@code |}), preserved from the
 * original:</p>
 * <pre>2017-01-01 13:00:00.000|192.168.1.1|GET|200|/home</pre>
 */
public final class AccessDetailLogFormat {

	/** Date format of the log lines. */
	private static final DateTimeFormatter DT_FORMAT =
			DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

	private AccessDetailLogFormat() {
	}

	/**
	 * Parses a line into an {@link AccessDetailLog}.
	 *
	 * @param line one line of the access log file
	 * @return the parsed detail
	 * @throws java.time.format.DateTimeParseException when the date is not in
	 *         the expected format
	 * @throws java.util.NoSuchElementException when the line has fewer than
	 *         five {@code |}-separated fields
	 */
	public static AccessDetailLog parse(final String line) {
		StringTokenizer inf = new StringTokenizer(line, "|");

		AccessDetailLog detail = new AccessDetailLog();
		detail.setDtAccess(LocalDateTime.parse(inf.nextToken(), DT_FORMAT));
		detail.setAddressIp(inf.nextToken());
		detail.setMethodHttp(inf.nextToken());
		detail.setReturnCode(inf.nextToken());
		detail.setLocalAccess(inf.nextToken());

		return detail;
	}

}
