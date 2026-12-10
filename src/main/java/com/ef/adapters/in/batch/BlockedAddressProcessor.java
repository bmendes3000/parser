package com.ef.adapters.in.batch;

import java.time.LocalDateTime;

import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.ef.domain.model.BlockedAddress;

/**
 * Stamps each address to block with the block date/time and the block
 * description, exactly as the original processor did: the block date is set
 * once per step, and the message is
 * {@code Ip address: X blocked for exceeding the limit of N DURATION accesses}.
 */
@Component("blockedAddressProcessor")
@StepScope
public class BlockedAddressProcessor implements ItemProcessor<BlockedAddress, BlockedAddress> {

	/** Threshold, from the {@code threshold} job parameter. */
	@Value("#{jobParameters['threshold']}")
	private String threshold;

	/** Duration, from the {@code duration} job parameter. */
	@Value("#{jobParameters['duration']}")
	private String duration;

	/** Block date/time, set once per step (as in the original). */
	private LocalDateTime dtBlock;

	@Override
	public BlockedAddress process(final BlockedAddress access) throws Exception {
		if (dtBlock == null) {
			dtBlock = LocalDateTime.now();
		}
		access.setDescription(BlockedAddress.buildDescription(
				access.getAddressIp(), Integer.parseInt(threshold), duration));
		access.setDtBlock(dtBlock);
		return access;
	}

}
