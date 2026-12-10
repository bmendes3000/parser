package com.ef.domain.ports.in;

import com.ef.domain.model.AccessDetailLog;

/**
 * Inbound port: saves one parsed access log line.
 */
public interface SaveAccessLogUseCase {

	/**
	 * Saves the access detail.
	 *
	 * @param detail the parsed log line
	 */
	void save(AccessDetailLog detail);

}
