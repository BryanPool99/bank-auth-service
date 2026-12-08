package com.bank.auth.application.exception;

/**
 * Raised when authentication fails because credentials are invalid or the account is blocked.
 */
public class InvalidCredentialsException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	/**
	 * Creates the exception without exposing which credential failed.
	 */
	public InvalidCredentialsException() {
		super("Invalid username or password");
	}
}
