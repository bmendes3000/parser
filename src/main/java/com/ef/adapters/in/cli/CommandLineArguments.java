package com.ef.adapters.in.cli;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.ef.domain.format.FilterParamsFormat;
import com.ef.domain.model.ParserArguments;
import com.ef.domain.model.TypeDuration;

/**
 * Parses and validates the command-line arguments.
 *
 * <p>Expected arguments (same as the original):</p>
 * <pre>--accesslog=/path/to/file --startDate=2017-01-01.13:00:00 --duration=hourly --threshold=100</pre>
 *
 * <p>Validation rules are preserved from the original
 * {@code ParamsFilterValidator}, including the error messages; the checks
 * were only made null-safe (the original threw {@code NullPointerException}
 * when a key was missing, and {@code ArrayIndexOutOfBoundsException} when an
 * argument had no {@code =}).</p>
 */
public final class CommandLineArguments {

	private CommandLineArguments() {
	}

	/**
	 * Parses and validates the arguments.
	 *
	 * @param args raw command-line arguments
	 * @return the validated arguments
	 * @throws InvalidArgumentsException with every validation error found
	 */
	public static ParserArguments parse(final String[] args) {
		List<String> errors = new ArrayList<>();

		if (args == null || args.length < 4) {
			errors.add("Please! send everything arguments to program execution");
			throw new InvalidArgumentsException(errors);
		}

		Map<String, String> values = new HashMap<>();
		for (String arg : args) {
			String cleaned = arg.startsWith("--") ? arg.substring(2) : arg;
			int equals = cleaned.indexOf('=');
			if (equals <= 0 || equals == cleaned.length() - 1) {
				errors.add("Invalid argument (expected --key=value): " + arg);
				continue;
			}
			values.put(cleaned.substring(0, equals), cleaned.substring(equals + 1));
		}

		String accessLog = values.get("accesslog");
		if (accessLog == null || accessLog.isEmpty()) {
			errors.add("Send path to access log");
		} else if (!new File(accessLog).exists()) {
			errors.add("File Not Found.");
		}

		String startDateValue = values.get("startDate");
		LocalDateTime startDate = null;
		if (startDateValue == null || startDateValue.isEmpty()) {
			errors.add("Send date for filter");
		} else {
			try {
				DateTimeFormatter format = FilterParamsFormat.DT_FORMAT;
				startDate = LocalDateTime.parse(startDateValue, format);
				if (!startDateValue.equals(startDate.format(format))) {
					errors.add("The format date isn't valid");
				}
			} catch (DateTimeParseException ex) {
				errors.add("Error on convert the date value");
			}
		}

		String durationValue = values.get("duration");
		TypeDuration duration = null;
		if (durationValue == null || durationValue.isEmpty()) {
			errors.add("Send duration for filter");
		} else if (TypeDuration.valueOfCode(durationValue) == null) {
			errors.add("The value sent in the duration parameter isn't correct");
		} else {
			duration = TypeDuration.valueOfCode(durationValue);
		}

		String thresholdValue = values.get("threshold");
		Integer threshold = null;
		if (thresholdValue == null || thresholdValue.isEmpty()) {
			errors.add("The value sent in the threshold parameter isn't correct");
		} else {
			try {
				threshold = Integer.valueOf(thresholdValue);
				if (threshold < 0) {
					errors.add("The value sent in the threshold parameter isn't correct");
					threshold = null;
				}
			} catch (NumberFormatException ex) {
				errors.add("The value sent in the threshold parameter isn't correct");
			}
		}

		if (!errors.isEmpty()) {
			throw new InvalidArgumentsException(errors);
		}
		return new ParserArguments(accessLog, startDate, duration, threshold);
	}

}
