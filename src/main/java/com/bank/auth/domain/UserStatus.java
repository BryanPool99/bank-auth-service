package com.bank.auth.domain;

import java.util.Locale;

/**
 * Lifecycle status of a user account.
 */
public enum UserStatus {

	/** The user can authenticate. */
	ACTIVE,

	/** The user is blocked and cannot authenticate. */
	INACTIVE;

	/**
	 * Parses a status name ignoring case.
	 *
	 * @param value status name
	 * @return the matching status
	 * @throws IllegalArgumentException if the value is null or unknown
	 */
	public static UserStatus from(String value) {
		if (value == null || value.isBlank()) {
			throw new IllegalArgumentException("Status is required");
		}
		try {
			return UserStatus.valueOf(value.trim().toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException exception) {
			throw new IllegalArgumentException("Unknown status: " + value);
		}
	}
}
