package com.ef.adapters.in.batch;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.stereotype.Component;

import com.ef.domain.model.BlockedAddress;
import com.ef.domain.ports.in.AccessFilterUseCase;

/**
 * Saves the blocks in the database and prints each blocked address on the
 * console, as the original writer did.
 */
@Component("blockedAddressWriter")
public class BlockedAddressWriter implements ItemWriter<BlockedAddress> {

	private static final Logger log = LoggerFactory.getLogger(BlockedAddressWriter.class);

	private final AccessFilterUseCase service;

	public BlockedAddressWriter(final AccessFilterUseCase service) {
		this.service = service;
	}

	@Override
	public void write(final Chunk<? extends BlockedAddress> chunk) throws Exception {
		log.debug("Writer prepared to save information");
		log.info("########Ips list Blocked ################");
		for (BlockedAddress block : chunk) {
			log.debug("Call service responsible for save information");
			service.save(block);
			log.info(block.getDescription());
		}
	}

}
