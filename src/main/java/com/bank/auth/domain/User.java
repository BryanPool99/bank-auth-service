package com.bank.auth.domain;

import java.util.Objects;

/**
 * Represents a bank user and its credentials in the domain.
 *
 * @param id persistent identifier, or {@code null} before persistence
 * @param username unique login name
 * @param passwordHash BCrypt hash of the user password
 * @param role security role assigned to the user
 * @param status account lifecycle status
 */
public record User(
		String id,
		String username,
		String passwordHash,
		UserRole role,
		UserStatus status) {

	/**
	 * Validates mandatory attributes and defaults the status to {@link UserStatus#ACTIVE}.
	 */
	public User {
		if (username == null || username.isBlank()) {
			throw new IllegalArgumentException("Username is required");
		}
		Objects.requireNonNull(passwordHash, "Password hash is required");
		Objects.requireNonNull(role, "Role is required");
		status = status == null ? UserStatus.ACTIVE : status;
	}

	/**
	 * Returns a copy with the supplied changes applied.
	 *
	 * @param newRole new role, or {@code null} to keep the current one
	 * @param newStatus new status, or {@code null} to keep the current one
	 * @param newPasswordHash new password hash, or {@code null} to keep the current one
	 * @return a new user instance with the applied changes
	 */
	public User apply(UserRole newRole, UserStatus newStatus, String newPasswordHash) {
		return new User(id, username,
				newPasswordHash != null ? newPasswordHash : passwordHash,
				newRole != null ? newRole : role,
				newStatus != null ? newStatus : status);
	}
}
