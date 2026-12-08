package com.bank.auth.domain;

import java.util.Locale;

/**
 * Roles supported by the bank security model.
 */
public enum UserRole {

	/** Full administrative access. */
	ADMIN,

	/** Staff member allowed to operate business flows. */
	SELLER,

	/** Bank client allowed to use its own products. */
	CLIENT;

	/**
	 * Parses a role name ignoring case.
	 *
	 * @param value role name
	 * @return the matching role
	 * @throws IllegalArgumentException if the value is null or unknown
	 */
	public static UserRole from(String value) {
		if (value == null || value.isBlank()) {
			throw new IllegalArgumentException("Role is required");
		}
		try {
			return UserRole.valueOf(value.trim().toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException exception) {
			throw new IllegalArgumentException("Unknown role: " + value);
		}
	}
}
