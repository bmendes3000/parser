package com.ef.domain.service;

import java.util.List;

import com.ef.domain.model.BlockedAddress;
import com.ef.domain.model.FilterParams;
import com.ef.domain.ports.in.AccessFilterUseCase;
import com.ef.domain.ports.out.BlockedAddressRepositoryPort;

/**
 * Domain service: finds the addresses to block and saves the blocks.
 */
public class AccessFilterService implements AccessFilterUseCase {

	private final BlockedAddressRepositoryPort repository;

	public AccessFilterService(final BlockedAddressRepositoryPort repository) {
		this.repository = repository;
	}

	@Override
	public List<BlockedAddress> findByParams(final FilterParams param) {
		return repository.findByParams(param);
	}

	@Override
	public void save(final BlockedAddress block) {
		repository.save(block);
	}

}
