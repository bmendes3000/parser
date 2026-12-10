package com.ef.domain.model;

import java.time.LocalDateTime;

/**
 * Filter for finding the addresses to block: the time window and the
 * access-count threshold.
 *
 * @param startDate start of the window (inclusive)
 * @param endDate end of the window (inclusive)
 * @param threshold an address is blocked when its access count in the window
 *                  is greater than this value
 */
public record FilterParams(LocalDateTime startDate, LocalDateTime endDate, Integer threshold) {
}
