package com.bank.auth.infrastructure.rest;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.bank.auth.application.model.AuthResult;
import com.bank.auth.application.port.in.AuthUseCase;
import com.bank.auth.domain.User;
import com.bank.auth.domain.UserRole;
import com.bank.auth.domain.UserStatus;
import com.bank.auth.infrastructure.rest.generated.model.LoginRequest;
import io.reactivex.rxjava3.core.Single;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

/**
 * Verifies the REST adapter keeps the authenticated principal available.
 */
class AuthControllerTest {

	private AuthUseCase authUseCase;

	private AuthController controller;

	/**
	 * Creates a controller with a mocked use case.
	 */
	@BeforeEach
	void setUp() {
		authUseCase = mock(AuthUseCase.class);
		controller = new AuthController(authUseCase, new AuthRestMapper());
	}

	/**
	 * Verifies login returns the issued token.
	 */
	@Test
	void loginReturnsIssuedToken() {
		LoginRequest request = new LoginRequest();
		request.setUsername("bryan");
		request.setPassword("secret123");
		when(authUseCase.login("bryan", "secret123"))
				.thenReturn(Single.just(new AuthResult("jwt", "Bearer", 3600, "bryan", "CLIENT")));

		controller.login(request)
				.test()
				.assertValue(response -> "jwt".equals(response.getBody().getAccessToken()));
	}

	/**
	 * Verifies the current-user endpoint reads the principal from the method argument.
	 */
	@Test
	void getCurrentUserUsesAuthenticatedPrincipal() {
		User user = new User("user-1", "bryan", "hash", UserRole.CLIENT, UserStatus.ACTIVE);
		when(authUseCase.currentUser("bryan")).thenReturn(Single.just(user));

		controller.getCurrentUser(new UsernamePasswordAuthenticationToken("bryan", null))
				.test()
				.assertValue(response -> "bryan".equals(response.getBody().getUsername())
						&& "CLIENT".equals(response.getBody().getRole()));
	}
}
