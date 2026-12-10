package com.ef.domain.model;

import java.time.LocalDateTime;

/**
 * Validated command-line arguments for one run of the parser job.
 *
 * @param accessLog path to the access log file
 * @param startDate start of the filter window
 * @param duration duration of the filter window
 * @param threshold an address is blocked when its access count in the window
 *                  is greater than this value
 */
public record ParserArguments(String accessLog, LocalDateTime startDate, TypeDuration duration, int threshold) {
}
