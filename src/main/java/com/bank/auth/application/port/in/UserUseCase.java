package com.bank.auth.application.port.in;

import com.bank.auth.domain.User;
import com.bank.auth.domain.UserRole;
import com.bank.auth.domain.UserUpdate;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;

/**
 * User management use cases.
 */
public interface UserUseCase {

	/**
	 * Registers a new user, encoding its password and publishing a creation event.
	 *
	 * @param username unique login name
	 * @param rawPassword plain password
	 * @param role role to assign
	 * @return the created user
	 */
	Single<User> create(String username, String rawPassword, UserRole role);

	/**
	 * Lists every registered user.
	 *
	 * @return a stream of users
	 */
	Flowable<User> findAll();

	/**
	 * Finds a user by identifier.
	 *
	 * @param id user identifier
	 * @return the matching user
	 */
	Single<User> findById(String id);

	/**
	 * Finds a user by username.
	 *
	 * @param username login name
	 * @return the matching user
	 */
	Single<User> findByUsername(String username);

	/**
	 * Checks whether a username is already registered.
	 *
	 * @param username login name
	 * @return {@code true} when the username exists
	 */
	Single<Boolean> existsByUsername(String username);

	/**
	 * Applies a partial update to a user.
	 *
	 * @param id user identifier
	 * @param update requested changes
	 * @return the updated user
	 */
	Single<User> update(String id, UserUpdate update);

	/**
	 * Deletes a user.
	 *
	 * @param id user identifier
	 * @return completion signal
	 */
	Completable delete(String id);
}
