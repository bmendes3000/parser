package com.ef.domain.model;

import java.time.LocalDateTime;

/**
 * An IP address blocked for exceeding the access threshold in a time window.
 */
public class BlockedAddress {

	/** Date/time the block was applied. */
	private LocalDateTime dtBlock;

	/** Blocked IP address. */
	private String addressIp;

	/** Access count threshold that was exceeded. */
	private Integer threshold;

	/** Description of the block, printed on the console by the writer. */
	private String description;

	public final LocalDateTime getDtBlock() {
		return dtBlock;
	}

	public final void setDtBlock(final LocalDateTime value) {
		this.dtBlock = value;
	}

	public final String getAddressIp() {
		return addressIp;
	}

	public final void setAddressIp(final String value) {
		this.addressIp = value;
	}

	public final Integer getThreshold() {
		return threshold;
	}

	public final void setThreshold(final Integer value) {
		this.threshold = value;
	}

	public final String getDescription() {
		return description;
	}

	public final void setDescription(final String value) {
		this.description = value;
	}

	/**
	 * Builds the block message exactly as the original job did.
	 *
	 * @param addressIp IP address that was blocked
	 * @param threshold threshold that was exceeded
	 * @param duration duration code as sent on the command line
	 *                 ({@code hourly} or {@code daily})
	 * @return the message stored in {@code TbBlockedAddress.description}
	 */
	public static String buildDescription(final String addressIp, final Integer threshold, final String duration) {
		return "Ip address: " + addressIp + " blocked for exceeding the limit of "
				+ threshold + " " + duration + " accesses";
	}

}
