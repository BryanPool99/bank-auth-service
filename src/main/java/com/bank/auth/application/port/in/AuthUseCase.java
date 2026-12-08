package com.bank.auth.application.port.in;

import com.bank.auth.application.model.AuthResult;
import com.bank.auth.domain.User;
import io.reactivex.rxjava3.core.Single;

/**
 * Authentication use cases.
 */
public interface AuthUseCase {

	/**
	 * Validates credentials and issues a JWT.
	 *
	 * @param username login name
	 * @param rawPassword plain password
	 * @return the issued token and identity
	 */
	Single<AuthResult> login(String username, String rawPassword);

	/**
	 * Resolves the currently authenticated user.
	 *
	 * @param username authenticated username
	 * @return the matching user
	 */
	Single<User> currentUser(String username);
}
