package com.bank.auth.application.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bank.auth.application.exception.DuplicateUsernameException;
import com.bank.auth.application.exception.InvalidCredentialsException;
import com.bank.auth.application.exception.UserNotFoundException;
import com.bank.auth.application.model.AuthResult;
import com.bank.auth.application.port.out.PasswordEncoderPort;
import com.bank.auth.application.port.out.TokenIssuerPort;
import com.bank.auth.application.port.out.UserEventPublisherPort;
import com.bank.auth.application.port.out.UserPersistencePort;
import com.bank.auth.domain.User;
import com.bank.auth.domain.UserRole;
import com.bank.auth.domain.UserStatus;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Verifies the auth and user use cases independently of their adapters.
 */
class AuthAndUserServiceTest {

	private UserPersistencePort persistencePort;

	private PasswordEncoderPort passwordEncoderPort;

	private UserEventPublisherPort eventPublisherPort;

	private TokenIssuerPort tokenIssuerPort;

	private UserService userService;

	private AuthService authService;

	/**
	 * Creates fresh test doubles before each test.
	 */
	@BeforeEach
	void setUp() {
		persistencePort = mock(UserPersistencePort.class);
		passwordEncoderPort = mock(PasswordEncoderPort.class);
		eventPublisherPort = mock(UserEventPublisherPort.class);
		tokenIssuerPort = mock(TokenIssuerPort.class);
		userService = new UserService(persistencePort, passwordEncoderPort, eventPublisherPort);
		authService = new AuthService(persistencePort, passwordEncoderPort, tokenIssuerPort);
	}

	/**
	 * Verifies a duplicated username is rejected.
	 */
	@Test
	void createRejectsDuplicatedUsername() {
		when(passwordEncoderPort.encode("secret123")).thenReturn("hash");
		when(persistencePort.findByUsername("bryan")).thenReturn(Maybe.just(user()));

		userService.create("bryan", "secret123", UserRole.CLIENT)
				.test()
				.assertError(DuplicateUsernameException.class);

		verify(persistencePort, never()).save(any(User.class));
	}

	/**
	 * Verifies a new user is stored and a creation event is published.
	 */
	@Test
	void createStoresUserAndPublishesEvent() {
		when(passwordEncoderPort.encode("secret123")).thenReturn("hash");
		when(persistencePort.findByUsername("bryan")).thenReturn(Maybe.empty());
		when(persistencePort.save(any(User.class)))
				.thenAnswer(invocation -> Single.just(invocation.<User>getArgument(0)));

		userService.create("bryan", "secret123", UserRole.CLIENT)
				.test()
				.assertValue(created -> "bryan".equals(created.username())
						&& "hash".equals(created.passwordHash())
						&& created.role() == UserRole.CLIENT)
				.assertComplete();

		verify(eventPublisherPort).publishUserCreated(any(User.class));
	}

	/**
	 * Verifies looking up an absent user signals the not-found error.
	 */
	@Test
	void findByIdEmitsNotFoundWhenUserDoesNotExist() {
		when(persistencePort.findById("missing")).thenReturn(Maybe.empty());

		userService.findById("missing")
				.test()
				.assertError(UserNotFoundException.class);
	}

	/**
	 * Verifies a wrong password is rejected without issuing a token.
	 */
	@Test
	void loginRejectsWrongPassword() {
		when(persistencePort.findByUsername("bryan")).thenReturn(Maybe.just(user()));
		when(passwordEncoderPort.matches("wrong", "hash")).thenReturn(false);

		authService.login("bryan", "wrong")
				.test()
				.assertError(InvalidCredentialsException.class);

		verify(tokenIssuerPort, never()).issue(any(User.class));
	}

	/**
	 * Verifies a successful login issues a token.
	 */
	@Test
	void loginIssuesTokenForValidCredentials() {
		AuthResult expected = new AuthResult("jwt", "Bearer", 3600, "bryan", "CLIENT");
		when(persistencePort.findByUsername("bryan")).thenReturn(Maybe.just(user()));
		when(passwordEncoderPort.matches("secret123", "hash")).thenReturn(true);
		when(tokenIssuerPort.issue(any(User.class))).thenReturn(Single.just(expected));

		authService.login("bryan", "secret123")
				.test()
				.assertValue(result -> "jwt".equals(result.accessToken()))
				.assertComplete();
	}

	/**
	 * Supplies a user with values used by the use-case tests.
	 *
	 * @return sample user
	 */
	private User user() {
		return new User("user-1", "bryan", "hash", UserRole.CLIENT, UserStatus.ACTIVE);
	}
}
