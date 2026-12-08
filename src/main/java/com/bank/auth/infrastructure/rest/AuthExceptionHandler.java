package com.bank.auth.infrastructure.rest;

import com.bank.auth.application.exception.DuplicateUsernameException;
import com.bank.auth.application.exception.InvalidCredentialsException;
import com.bank.auth.application.exception.UserNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Converts application exceptions into stable HTTP responses.
 */
@RestControllerAdvice
public class AuthExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(AuthExceptionHandler.class);

	/**
	 * Translates a missing user into HTTP 404.
	 *
	 * @param exception missing user error
	 * @return empty HTTP 404
	 */
	@ExceptionHandler(UserNotFoundException.class)
	public ResponseEntity<Void> handleNotFound(UserNotFoundException exception) {
		log.warn("Auth request rejected: resource not found");
		return ResponseEntity.notFound().build();
	}

	/**
	 * Translates a duplicated username into HTTP 409.
	 *
	 * @param exception duplicate username error
	 * @return empty HTTP 409
	 */
	@ExceptionHandler(DuplicateUsernameException.class)
	public ResponseEntity<Void> handleDuplicate(DuplicateUsernameException exception) {
		log.warn("Auth request rejected: duplicate username");
		return ResponseEntity.status(HttpStatus.CONFLICT).build();
	}

	/**
	 * Translates invalid credentials into HTTP 401.
	 *
	 * @param exception invalid credentials error
	 * @return empty HTTP 401
	 */
	@ExceptionHandler(InvalidCredentialsException.class)
	public ResponseEntity<Void> handleInvalidCredentials(InvalidCredentialsException exception) {
		log.warn("Auth request rejected: invalid credentials");
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
	}

	/**
	 * Translates invalid input into HTTP 400.
	 *
	 * @param exception invalid input error
	 * @return empty HTTP 400
	 */
	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<Void> handleInvalidInput(IllegalArgumentException exception) {
		log.warn("Auth request rejected: invalid input");
		return ResponseEntity.badRequest().build();
	}

	/**
	 * Logs an unexpected failure and returns HTTP 500.
	 *
	 * @param exception unexpected error
	 * @return empty HTTP 500
	 */
	@ExceptionHandler(Exception.class)
	public ResponseEntity<Void> handleUnexpected(Exception exception) {
		log.error("Unexpected error while handling auth request", exception);
		return ResponseEntity.internalServerError().build();
	}
}
