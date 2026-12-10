package com.ef.domain.ports.in;

import java.util.List;

import com.ef.domain.model.BlockedAddress;
import com.ef.domain.model.FilterParams;

/**
 * Inbound port: finds the addresses to block and saves the blocks.
 */
public interface AccessFilterUseCase {

	/**
	 * Finds the addresses whose access count in the filter window exceeds
	 * the threshold.
	 *
	 * @param param filter parameters
	 * @return the addresses to block
	 */
	List<BlockedAddress> findByParams(FilterParams param);

	/**
	 * Saves a block.
	 *
	 * @param block the block to save
	 */
	void save(BlockedAddress block);

}
