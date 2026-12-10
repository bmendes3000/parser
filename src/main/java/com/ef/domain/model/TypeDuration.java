package com.ef.domain.model;

/**
 * Duration of the filter window, as sent on the command line.
 */
public enum TypeDuration {

	Hourly("hourly"),
	Daily("daily");

	/** Duration code, as sent on the command line. */
	private final String code;

	private TypeDuration(final String arg) {
		this.code = arg;
	}

	public final String getCode() {
		return code;
	}

	/**
	 * Returns the duration for the given code, or {@code null} when the code
	 * is not {@code hourly} nor {@code daily}.
	 */
	public static TypeDuration valueOfCode(final String value) {
		if (value == null) {
			return null;
		}
		if (Hourly.code.equalsIgnoreCase(value)) {
			return Hourly;
		} else if (Daily.code.equalsIgnoreCase(value)) {
			return Daily;
		}
		return null;
	}

}
