package com.ef.adapters.in.cli;

import java.util.List;

/**
 * Thrown when the command-line arguments fail validation. Carries every
 * validation error found, so the runner can log them all at once (as the
 * original validator did with Spring's {@code Errors}).
 */
public class InvalidArgumentsException extends IllegalArgumentException {

	private final List<String> errors;

	public InvalidArgumentsException(final List<String> errors) {
		super(String.join("; ", errors));
		this.errors = List.copyOf(errors);
	}

	public List<String> getErrors() {
		return errors;
	}

}
