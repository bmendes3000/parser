package com.ef.domain.service;

import com.ef.domain.model.AccessDetailLog;
import com.ef.domain.ports.in.SaveAccessLogUseCase;
import com.ef.domain.ports.out.AccessLogRepositoryPort;

/**
 * Domain service: saves parsed access log lines.
 */
public class AccessLogService implements SaveAccessLogUseCase {

	private final AccessLogRepositoryPort repository;

	public AccessLogService(final AccessLogRepositoryPort repository) {
		this.repository = repository;
	}

	@Override
	public void save(final AccessDetailLog detail) {
		repository.save(detail);
	}

}
