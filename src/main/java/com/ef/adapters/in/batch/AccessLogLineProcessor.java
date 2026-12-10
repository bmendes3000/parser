package com.ef.adapters.in.batch;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.stereotype.Component;

import com.ef.domain.format.AccessDetailLogFormat;
import com.ef.domain.model.AccessDetailLog;

/**
 * Parses one access log line into an {@link AccessDetailLog}.
 */
@Component("accessLogLineProcessor")
public class AccessLogLineProcessor implements ItemProcessor<String, AccessDetailLog> {

	private static final Logger log = LoggerFactory.getLogger(AccessLogLineProcessor.class);

	@Override
	public AccessDetailLog process(final String line) throws Exception {
		log.debug("Transform line for object access detail");
		AccessDetailLog detail = AccessDetailLogFormat.parse(line);

		log.debug("Checking primary key item");
		if (detail.getDtAccess() == null) {
			log.error("The date of access is null, please check {}", detail);
		}
		if (detail.getLocalAccess() == null) {
			log.error("The ip of access is null, please check {}", detail);
		}

		log.debug("Process finally, send information for writer");
		return detail;
	}

}
