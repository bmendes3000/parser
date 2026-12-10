package com.ef.domain.service;

import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ef.domain.model.AccessDetailLog;
import com.ef.domain.ports.out.AccessLogRepositoryPort;

/**
 * Unit tests for the domain service, without Spring.
 */
@ExtendWith(MockitoExtension.class)
class AccessLogServiceTest {

	@Mock
	private AccessLogRepositoryPort repository;

	@Test
	void saveDelegatesToTheRepository() {
		AccessLogService service = new AccessLogService(repository);
		AccessDetailLog detail = new AccessDetailLog();
		detail.setAddressIp("192.168.1.10");

		service.save(detail);

		verify(repository).save(detail);
	}

}
