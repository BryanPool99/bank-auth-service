package com.bank.auth.application.port.out;

/**
 * Output port for password hashing and verification.
 */
public interface PasswordEncoderPort {

	/**
	 * Hashes a plain password.
	 *
	 * @param rawPassword plain password
	 * @return the hash
	 */
	String encode(String rawPassword);

	/**
	 * Verifies a plain password against a stored hash.
	 *
	 * @param rawPassword plain password
	 * @param encodedPassword stored hash
	 * @return {@code true} when the password matches
	 */
	boolean matches(String rawPassword, String encodedPassword);
}
