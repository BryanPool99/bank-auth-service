package com.bank.auth.application.service;

import com.bank.auth.application.exception.InvalidCredentialsException;
import com.bank.auth.application.exception.UserNotFoundException;
import com.bank.auth.application.model.AuthResult;
import com.bank.auth.application.port.in.AuthUseCase;
import com.bank.auth.application.port.out.PasswordEncoderPort;
import com.bank.auth.application.port.out.TokenIssuerPort;
import com.bank.auth.application.port.out.UserPersistencePort;
import com.bank.auth.domain.User;
import com.bank.auth.domain.UserStatus;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Implements authentication use cases.
 */
@Service
@RequiredArgsConstructor
public class AuthService implements AuthUseCase {

	private static final Logger log = LoggerFactory.getLogger(AuthService.class);

	private final UserPersistencePort persistencePort;

	private final PasswordEncoderPort passwordEncoderPort;

	private final TokenIssuerPort tokenIssuerPort;

	/**
	 * Validates credentials and status, then issues a token.
	 *
	 * @param username login name
	 * @param rawPassword plain password
	 * @return the issued token and identity
	 */
	@Override
	public Single<AuthResult> login(String username, String rawPassword) {
		return persistencePort.findByUsername(username)
				.switchIfEmpty(Maybe.error(new InvalidCredentialsException()))
				.flatMapSingle(user -> {
					if (user.status() != UserStatus.ACTIVE
							|| !passwordEncoderPort.matches(rawPassword, user.passwordHash())) {
						return Single.error(new InvalidCredentialsException());
					}
					return tokenIssuerPort.issue(user);
				})
				.toSingle()
				.doOnSuccess(result -> log.info("Issued token for user={}", result.username()));
	}

	/**
	 * Resolves the authenticated user from its username.
	 *
	 * @param username authenticated username
	 * @return the matching user
	 */
	@Override
	public Single<User> currentUser(String username) {
		return persistencePort.findByUsername(username)
				.switchIfEmpty(Maybe.error(new UserNotFoundException(username)))
				.toSingle();
	}
}
