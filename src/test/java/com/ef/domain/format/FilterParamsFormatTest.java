package com.ef.domain.format;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import com.ef.domain.model.FilterParams;

class FilterParamsFormatTest {

	@Test
	void hourlyEndsOneHourAfterStart() {
		FilterParams params = FilterParamsFormat.parse("2017-01-01.13:00:00", 100, "hourly");

		assertEquals(LocalDateTime.of(2017, 1, 1, 13, 0, 0), params.startDate());
		assertEquals(LocalDateTime.of(2017, 1, 1, 14, 0, 0), params.endDate());
		assertEquals(100, params.threshold());
	}

	@Test
	void dailyEndsOneDayAfterStart() {
		FilterParams params = FilterParamsFormat.parse("2017-01-01.13:00:00", 100, "daily");

		assertEquals(LocalDateTime.of(2017, 1, 2, 13, 0, 0), params.endDate());
	}

	@Test
	void durationIsCaseInsensitive() {
		FilterParams params = FilterParamsFormat.parse("2017-01-01.13:00:00", 100, "HOURLY");

		assertEquals(LocalDateTime.of(2017, 1, 1, 14, 0, 0), params.endDate());
	}

	@Test
	void unknownDurationLeavesEndDateEqualToStartDate() {
		// Quirk preserved from the original: an unknown duration neither adds
		// an hour nor a day. The command-line validator rejects unknown
		// durations before the job runs, so this is unreachable in practice.
		FilterParams params = FilterParamsFormat.parse("2017-01-01.13:00:00", 100, "weekly");

		assertEquals(params.startDate(), params.endDate());
	}

}
