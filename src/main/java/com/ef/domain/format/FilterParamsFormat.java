package com.ef.domain.format;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import com.ef.domain.model.FilterParams;
import com.ef.domain.model.TypeDuration;

/**
 * Builds the {@link FilterParams} for the block step from the raw job
 * parameters.
 */
public final class FilterParamsFormat {

	/** Date format of the {@code startDate} command-line argument. */
	public static final DateTimeFormatter DT_FORMAT =
			DateTimeFormatter.ofPattern("yyyy-MM-dd.HH:mm:ss");

	private FilterParamsFormat() {
	}

	/**
	 * Parses the filter parameters.
	 *
	 * @param startDate start of the window, as {@code yyyy-MM-dd.HH:mm:ss}
	 * @param threshold access-count threshold
	 * @param duration duration code ({@code hourly} or {@code daily})
	 * @return the filter parameters
	 */
	public static FilterParams parse(final String startDate,
			final Integer threshold, final String duration) {
		LocalDateTime start = LocalDateTime.parse(startDate, DT_FORMAT);
		return new FilterParams(start, calculateEndDate(start, TypeDuration.valueOfCode(duration)), threshold);
	}

	/**
	 * Calculates the end of the window: start + 1 hour for {@code hourly},
	 * start + 1 day for {@code daily}.
	 *
	 * <p>Note: an unknown duration leaves the end date equal to the start
	 * date, exactly as the original code did (the command-line validator
	 * rejects unknown durations before the job runs).</p>
	 */
	private static LocalDateTime calculateEndDate(final LocalDateTime start, final TypeDuration type) {
		if (TypeDuration.Daily.equals(type)) {
			return start.plusDays(1);
		} else if (TypeDuration.Hourly.equals(type)) {
			return start.plusHours(1);
		}
		return start;
	}

}
