package com.bank.auth.infrastructure.persistence.mongo;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Mono;

/**
 * Reactive Spring Data repository for user documents.
 */
public interface UserMongoRepository extends ReactiveMongoRepository<UserDocument, String> {

	/**
	 * Finds a user document by its unique username.
	 *
	 * @param username login name
	 * @return the matching document, or empty
	 */
	Mono<UserDocument> findByUsername(String username);
}
