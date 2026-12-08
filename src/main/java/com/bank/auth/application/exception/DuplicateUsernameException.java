package com.bank.auth.application.exception;

/**
 * Raised when a username is already registered.
 */
public class DuplicateUsernameException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	/**
	 * Creates the exception for the given username.
	 *
	 * @param username duplicated username
	 */
	public DuplicateUsernameException(String username) {
		super("Username already registered: " + username);
	}
}
