package com.ef.domain.ports.out;

import com.ef.domain.model.AccessDetailLog;

/**
 * Outbound port: persistence of parsed access log lines.
 */
public interface AccessLogRepositoryPort {

	/**
	 * Saves the access detail.
	 *
	 * @param detail the parsed log line
	 */
	void save(AccessDetailLog detail);

}
