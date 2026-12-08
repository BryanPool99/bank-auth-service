package com.bank.auth.infrastructure.kafka;

/**
 * Event published when a user is created.
 *
 * @param id user identifier
 * @param username login name
 * @param role assigned role
 */
public record UserCreatedEvent(String id, String username, String role) {
}
