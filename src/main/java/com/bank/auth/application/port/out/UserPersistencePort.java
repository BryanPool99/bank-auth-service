package com.bank.auth.application.port.out;

import com.bank.auth.domain.User;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;

/**
 * Output port for user persistence.
 */
public interface UserPersistencePort {

	/**
	 * Persists a user.
	 *
	 * @param user user to store
	 * @return the stored user
	 */
	Single<User> save(User user);

	/**
	 * Lists all users.
	 *
	 * @return a stream of users
	 */
	Flowable<User> findAll();

	/**
	 * Finds a user by identifier.
	 *
	 * @param id user identifier
	 * @return the matching user, or empty
	 */
	Maybe<User> findById(String id);

	/**
	 * Finds a user by username.
	 *
	 * @param username login name
	 * @return the matching user, or empty
	 */
	Maybe<User> findByUsername(String username);

	/**
	 * Deletes a user by identifier.
	 *
	 * @param id user identifier
	 * @return completion signal
	 */
	Completable deleteById(String id);
}
