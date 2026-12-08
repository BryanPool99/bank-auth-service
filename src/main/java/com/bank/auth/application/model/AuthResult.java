package com.bank.auth.application.model;

/**
 * Result of a successful authentication: an access token plus the authenticated identity.
 *
 * @param accessToken signed JWT
 * @param tokenType token scheme, always {@code Bearer}
 * @param expiresIn token lifetime in seconds
 * @param username authenticated username
 * @param role authenticated role name
 */
public record AuthResult(
		String accessToken,
		String tokenType,
		long expiresIn,
		String username,
		String role) {
}
