package com.bank.auth.application.port.out;

import com.bank.auth.domain.User;

/**
 * Output port for user lifecycle events.
 */
public interface UserEventPublisherPort {

	/**
	 * Publishes a user-created event.
	 *
	 * @param user created user
	 */
	void publishUserCreated(User user);
}
