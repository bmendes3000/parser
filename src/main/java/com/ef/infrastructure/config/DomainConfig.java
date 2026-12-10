package com.ef.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ef.domain.ports.in.AccessFilterUseCase;
import com.ef.domain.ports.in.SaveAccessLogUseCase;
import com.ef.domain.ports.out.AccessLogRepositoryPort;
import com.ef.domain.ports.out.BlockedAddressRepositoryPort;
import com.ef.domain.service.AccessFilterService;
import com.ef.domain.service.AccessLogService;

/**
 * Wiring of the domain services (hexagonal ports).
 */
@Configuration
public class DomainConfig {

	@Bean
	public SaveAccessLogUseCase saveAccessLogUseCase(final AccessLogRepositoryPort repository) {
		return new AccessLogService(repository);
	}

	@Bean
	public AccessFilterUseCase accessFilterUseCase(final BlockedAddressRepositoryPort repository) {
		return new AccessFilterService(repository);
	}

}
