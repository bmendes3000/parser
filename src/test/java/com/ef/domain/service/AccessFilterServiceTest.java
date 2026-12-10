package com.ef.domain.service;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ef.domain.model.BlockedAddress;
import com.ef.domain.model.FilterParams;
import com.ef.domain.ports.out.BlockedAddressRepositoryPort;

/**
 * Unit tests for the domain service, without Spring.
 */
@ExtendWith(MockitoExtension.class)
class AccessFilterServiceTest {

	@Mock
	private BlockedAddressRepositoryPort repository;

	@Test
	void findByParamsDelegatesToTheRepository() {
		AccessFilterService service = new AccessFilterService(repository);
		FilterParams params = new FilterParams(
				LocalDateTime.of(2017, 1, 1, 13, 0, 0),
				LocalDateTime.of(2017, 1, 1, 14, 0, 0), 100);
		List<BlockedAddress> expected = List.of(new BlockedAddress());
		when(repository.findByParams(params)).thenReturn(expected);

		assertSame(expected, service.findByParams(params));
	}

	@Test
	void saveDelegatesToTheRepository() {
		AccessFilterService service = new AccessFilterService(repository);
		BlockedAddress block = new BlockedAddress();
		block.setAddressIp("192.168.1.10");

		service.save(block);

		verify(repository).save(block);
	}

}
