package com.bank.auth.application.service;

import com.bank.auth.application.exception.DuplicateUsernameException;
import com.bank.auth.application.exception.UserNotFoundException;
import com.bank.auth.application.port.in.UserUseCase;
import com.bank.auth.application.port.out.PasswordEncoderPort;
import com.bank.auth.application.port.out.UserEventPublisherPort;
import com.bank.auth.application.port.out.UserPersistencePort;
import com.bank.auth.domain.User;
import com.bank.auth.domain.UserRole;
import com.bank.auth.domain.UserStatus;
import com.bank.auth.domain.UserUpdate;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Implements user management use cases.
 */
@Service
@RequiredArgsConstructor
public class UserService implements UserUseCase {

	private static final Logger log = LoggerFactory.getLogger(UserService.class);

	private final UserPersistencePort persistencePort;

	private final PasswordEncoderPort passwordEncoderPort;

	private final UserEventPublisherPort eventPublisherPort;

	/**
	 * Registers a user when the username is free, encoding its password and publishing an event.
	 *
	 * @param username unique login name
	 * @param rawPassword plain password
	 * @param role role to assign
	 * @return the created user
	 */
	@Override
	public Single<User> create(String username, String rawPassword, UserRole role) {
		if (rawPassword == null || rawPassword.isBlank()) {
			return Single.error(new IllegalArgumentException("Password is required"));
		}
		String passwordHash = passwordEncoderPort.encode(rawPassword);
		return persistencePort.findByUsername(username)
				.isEmpty()
				.flatMap(absent -> Boolean.TRUE.equals(absent)
						? persistencePort.save(new User(null, username, passwordHash, role, UserStatus.ACTIVE))
						: Single.error(new DuplicateUsernameException(username)))
				.doOnSuccess(created -> {
					log.info("Created user id={} role={}", created.id(), created.role());
					eventPublisherPort.publishUserCreated(created);
				});
	}

	/**
	 * Streams every registered user.
	 *
	 * @return a stream of users
	 */
	@Override
	public Flowable<User> findAll() {
		return persistencePort.findAll();
	}

	/**
	 * Finds a user or signals that the identifier does not exist.
	 *
	 * @param id user identifier
	 * @return the matching user
	 */
	@Override
	public Single<User> findById(String id) {
		return persistencePort.findById(id)
				.switchIfEmpty(Maybe.error(new UserNotFoundException(id)))
				.toSingle();
	}

	/**
	 * Finds a user by username or signals that it does not exist.
	 *
	 * @param username login name
	 * @return the matching user
	 */
	@Override
	public Single<User> findByUsername(String username) {
		return persistencePort.findByUsername(username)
				.switchIfEmpty(Maybe.error(new UserNotFoundException(username)))
				.toSingle();
	}

	/**
	 * Checks whether a username is already registered.
	 *
	 * @param username login name
	 * @return {@code true} when the username exists
	 */
	@Override
	public Single<Boolean> existsByUsername(String username) {
		return persistencePort.findByUsername(username).isEmpty().map(empty -> !empty);
	}

	/**
	 * Applies a partial update to a user, re-hashing the password when supplied.
	 *
	 * @param id user identifier
	 * @param update requested changes
	 * @return the updated user
	 */
	@Override
	public Single<User> update(String id, UserUpdate update) {
		return findById(id)
				.map(current -> {
					String passwordHash = update.password() != null
							? passwordEncoderPort.encode(update.password())
							: current.passwordHash();
					return current.apply(update.role(), update.status(), passwordHash);
				})
				.flatMap(persistencePort::save)
				.doOnSuccess(updated -> log.info("Updated user id={}", updated.id()));
	}

	/**
	 * Deletes a user after verifying that it exists.
	 *
	 * @param id user identifier
	 * @return completion signal
	 */
	@Override
	public Completable delete(String id) {
		return findById(id)
				.flatMapCompletable(user -> persistencePort.deleteById(id))
				.doOnComplete(() -> log.info("Deleted user id={}", id));
	}
}
