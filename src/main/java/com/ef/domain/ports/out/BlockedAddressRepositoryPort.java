package com.ef.domain.ports.out;

import java.util.List;

import com.ef.domain.model.BlockedAddress;
import com.ef.domain.model.FilterParams;

/**
 * Outbound port: persistence of blocked addresses.
 */
public interface BlockedAddressRepositoryPort {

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
