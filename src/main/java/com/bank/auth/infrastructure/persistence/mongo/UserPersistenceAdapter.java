package com.bank.auth.infrastructure.persistence.mongo;

import com.bank.auth.application.exception.DuplicateUsernameException;
import com.bank.auth.application.port.out.UserPersistencePort;
import com.bank.auth.domain.User;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;

/**
 * Implements user persistence with MongoDB.
 */
@Repository
@RequiredArgsConstructor
public class UserPersistenceAdapter implements UserPersistencePort {

	private final UserMongoRepository repository;

	private final UserDocumentMapper mapper;

	/**
	 * Stores a user and translates unique-index violations into a domain error.
	 *
	 * @param user user to persist
	 * @return the stored user
	 */
	@Override
	public Single<User> save(User user) {
		return Single.fromPublisher(repository.save(mapper.toDocument(user))
				.map(mapper::toDomain)
				.onErrorMap(DuplicateKeyException.class,
						exception -> new DuplicateUsernameException(user.username())));
	}

	/**
	 * Streams every user document.
	 *
	 * @return a stream of users
	 */
	@Override
	public Flowable<User> findAll() {
		return Flowable.fromPublisher(repository.findAll().map(mapper::toDomain));
	}

	/**
	 * Retrieves a user by identifier.
	 *
	 * @param id user identifier
	 * @return the matching user, or empty
	 */
	@Override
	public Maybe<User> findById(String id) {
		return Maybe.fromPublisher(repository.findById(id).map(mapper::toDomain));
	}

	/**
	 * Retrieves a user by username.
	 *
	 * @param username login name
	 * @return the matching user, or empty
	 */
	@Override
	public Maybe<User> findByUsername(String username) {
		return Maybe.fromPublisher(repository.findByUsername(username).map(mapper::toDomain));
	}

	/**
	 * Deletes a user by identifier.
	 *
	 * @param id user identifier
	 * @return completion signal
	 */
	@Override
	public Completable deleteById(String id) {
		return Completable.fromPublisher(repository.deleteById(id));
	}
}
