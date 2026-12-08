package com.bank.auth.domain;

/**
 * Partial update applied to a user.
 *
 * @param role new role, or {@code null} to keep it
 * @param status new status, or {@code null} to keep it
 * @param password new plain password, or {@code null} to keep the current one
 */
public record UserUpdate(UserRole role, UserStatus status, String password) {
}
