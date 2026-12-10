package com.ef.adapters.in.batch;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.stereotype.Component;

import com.ef.domain.model.AccessDetailLog;
import com.ef.domain.ports.in.SaveAccessLogUseCase;

/**
 * Saves the parsed access log lines in the database.
 */
@Component("accessLogWriter")
public class AccessLogWriter implements ItemWriter<AccessDetailLog> {

	private static final Logger log = LoggerFactory.getLogger(AccessLogWriter.class);

	private final SaveAccessLogUseCase service;

	public AccessLogWriter(final SaveAccessLogUseCase service) {
		this.service = service;
	}

	@Override
	public void write(final Chunk<? extends AccessDetailLog> chunk) throws Exception {
		log.debug("Writer prepared to save information");
		for (AccessDetailLog detail : chunk) {
			log.debug("Call service responsible for save information");
			service.save(detail);
		}
	}

}
