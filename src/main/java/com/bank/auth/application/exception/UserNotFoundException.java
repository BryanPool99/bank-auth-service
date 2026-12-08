package com.bank.auth.application.exception;

/**
 * Raised when a user identified by id does not exist.
 */
public class UserNotFoundException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	/**
	 * Creates the exception for the given identifier.
	 *
	 * @param id missing user identifier
	 */
	public UserNotFoundException(String id) {
		super("User not found: " + id);
	}
}
